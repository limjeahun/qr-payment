package qr.payment.common.pipeline;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.DefaultTransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 각기 다른 결과 타입을 갖는 비동기 작업을 병렬 처리하는 Pipeline
 *
 * @param <T> 모든 작업에 공통으로 사용될 입력 파라미터 타입
 */
@Slf4j
@RequiredArgsConstructor
public class TypedThreadAsyncPipeline<T> {

    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;
    private final Map<String, CompletableFuture<?>> taskFutures = new LinkedHashMap<>();
    private T inputParameter;

    /**
     * addTask 에 사용할 파라미터 세팅
     * @param parameter 파라미터
     * @return TypedThreadAsyncPipeline<T>
     */
    public TypedThreadAsyncPipeline<T> withParameter(T parameter) {
        this.inputParameter = parameter;
        return this;
    }

    /**
     * 결과 타입을 지정할 수 있는 단일 비동기 작업을 추가합니다.
     *
     * @param taskKey    작업 식별 및 결과 타입을 위한 TaskKey
     * @param taskFunction 실행할 작업 함수
     * @param <V>        이 작업의 결과 타입
     * @return 현재 파이프라인 인스턴스
     */
    public <V> TypedThreadAsyncPipeline<T> addTask(TaskKey<V> taskKey, Function<T, V> taskFunction) {
        taskFutures.put(
                taskKey.name(),
                CompletableFuture.supplyAsync(
                        () -> taskFunction.apply(inputParameter),
                        threadPoolTaskExecutor
                )
        );
        return this;
    }

    /**
     * 특정 작업에 대한 예외 처리를 추가합니다.
     *
     * @param taskKey 예외 처리를 추가할 작업의 키
     * @param fn      예외 발생 시 실행할 함수
     * @param <V>     해당 작업의 결과 타입
     * @return 현재 파이프라인 인스턴스
     */
    @SuppressWarnings("unchecked")
    public <V> TypedThreadAsyncPipeline<T> addException(TaskKey<V> taskKey, Function<Throwable, ? extends V> fn) {
        CompletableFuture<V> future = (CompletableFuture<V>) taskFutures.get(taskKey.name());
        if (future != null) {
            taskFutures.put(taskKey.name(), future.exceptionally(fn));
        }
        return this;
    }

    /**
     * 트랜잭션 템플릿을 이용한 비동기 작업 추가
     * @param taskKey 작업 키
     * @param taskFunction 비동기 작업 정의
     * @param txTemplate 트랜잭션 관리
     * @return 현재 파이프라인 인스턴스
     */
    public <V> TypedThreadAsyncPipeline<T> addTaskTransactional(
            TaskKey<V> taskKey,
            Function<T, V> taskFunction,
            TransactionTemplate txTemplate
    ) {
        taskFutures.put(
                taskKey.name(),
                CompletableFuture.supplyAsync(
                        () -> txTemplate.execute(status -> taskFunction.apply(inputParameter)),
                        threadPoolTaskExecutor
                )
        );
        return this;
    }

    /**
     * Tx 매니저 + 옵션을 받아 TransactionTemplate을 즉석 생성
     * (Task 마다 다른 옵션 지정 가능: 전파/격리/읽기전용/타임아웃/이름 등)
     * @param taskKey 작업 키
     * @param taskFunction 비동기 작업 정의
     * @param txManager 트랜잭션 관리
     * @param txDefCustomizer
     * @return 현재 파이프라인 인스턴스
     */
    public <V> TypedThreadAsyncPipeline<T> addTaskTransactional(
            TaskKey<V> taskKey,
            Function<T, V> taskFunction,
            PlatformTransactionManager txManager,
            Consumer<DefaultTransactionDefinition> txDefCustomizer
    ) {
        DefaultTransactionDefinition def = new DefaultTransactionDefinition();
        if (txDefCustomizer != null) txDefCustomizer.accept(def);
        TransactionTemplate txTemplate = new TransactionTemplate(txManager, def);
        return addTaskTransactional(taskKey, taskFunction, txTemplate);
    }

    /**
     * @param taskKey 작업 키
     * @param taskFunction 비동기 작업 정의
     * @param txManager 트랜잭션 관리
     * @return 현재 파이프라인 인스턴스
     */
    public <V> TypedThreadAsyncPipeline<T> addTaskTransactional(
            TaskKey<V> taskKey,
            Function<T, V> taskFunction,
            PlatformTransactionManager txManager
    ) {
        // 기본 옵션: REQUIRED, DEFAULT ISOLATION, no timeout, readOnly=false
        TransactionTemplate txTemplate = new TransactionTemplate(txManager);
        txTemplate.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRED);
        txTemplate.setReadOnly(false);

        return addTaskTransactional(taskKey, taskFunction, txTemplate);
    }

    /**
     * 등록된 모든 비동기 작업을 실행하고 결과를 PipelineResult 객체로 반환
     *
     * @return 타입 안전한 결과 컨테이너
     */
    @SneakyThrows
    public PipelineResult executeAndGetResults() {
        // 모든 작업이 완료될 때까지 기다림
        CompletableFuture.allOf(taskFutures.values().toArray(new CompletableFuture[0])).join();

        // 각 CompletableFuture의 결과를 수집하여 Map을 생성
        Map<String, Object> resultMap = taskFutures.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().join(), // join()으로 결과 추출
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        clear();
        return new PipelineResult(resultMap);
    }

    public void clear() {
        taskFutures.clear();
        inputParameter = null;
    }

    /**
     * 작업의 식별자이자 결과 타입을 지정하는 타입 안전 키
     *
     * @param <V> 이 키와 연결된 작업의 결과 타입
     */
    public record TaskKey<V>(String name) { }

    /**
     * 최종 실행 결과를 담는 타입 안전 컨테이너
     */
    @RequiredArgsConstructor
    public static class PipelineResult {
        private final Map<String, Object> results;

        /**
         * TaskKey를 사용하여 타입 캐스팅 없이 안전하게 결과를 가져옵니다.
         * @param key 결과를 조회할 때 사용할 키
         * @return TaskKey 에 지정된 타입의 결과 객체
         */
        @SuppressWarnings("unchecked")
        public <V> V get(TaskKey<V> key) {
            return (V) results.get(key.name());
        }

        /**
         * 모든 결과를 Map<String, Object> 형태로 반환합니다.
         * @return 결과 맵
         */
        public Map<String, Object> asMap() {
            return results;
        }
    }

}
