package qr.payment.common.pipeline;

import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * 비동기 파이프라인 처리 유틸리티 클래스
 * CompletableFuture와 Thread를 조합한 병렬 처리 제공
 * @param <T> 입력 파라미터 타입
 * @param <R> 결과 타입
 */
@Slf4j
@RequiredArgsConstructor
public class ThreadAsyncPipeline<T, R> {
    private final ThreadPoolTaskExecutor threadPoolTaskExecutor;
    private final Map<String, CompletableFuture<R>> taskFutures = new LinkedHashMap<>();
    private T inputParameter;

    /**
     * 입력 파라미터 설정
     *
     * @param parameter 모든 비동기 작업에서 사용할 입력 파라미터
     * @return ThreadAsyncPipeline<T, R>
     */
    public ThreadAsyncPipeline<T, R> withParameter(T parameter) {
        this.inputParameter = parameter;
        return this;
    }

    /**
     * 단일 비동기 작업 추가
     *
     * @param taskKey 작업 식별 키
     * @param taskFunction 실행할 작업 함수
     * @return ThreadAsyncPipeline<T, R>
     */
    public ThreadAsyncPipeline<T, R> addTask(String taskKey, Function<T, R> taskFunction) {
        taskFutures.put(
                taskKey,
                CompletableFuture.supplyAsync(
                        () -> taskFunction.apply(inputParameter),
                        threadPoolTaskExecutor
                )
        );
        return this;
    }

    /**
     * 단일 비동기 작업 시 exception 처리
     * @param taskKey 작업 식별 키
     * @param fn 예외 발생 시 실행할 함수
     * @return ThreadAsyncPipeline<T, R>
     */
    public ThreadAsyncPipeline<T, R> addException(String taskKey, Function<Throwable, ? extends R> fn) {
        CompletableFuture<R> future = taskFutures.get(taskKey);
        if (future == null) return this;
        taskFutures.put(taskKey, future.exceptionally(fn));
        return this;
    }

    /**
     * 여러 비동기 작업을 일괄 추가
     *
     * @param taskEntries 작업 키와 함수의 매핑
     * @return 현재 파이프라인 인스턴스 (메서드 체이닝용)
     */
    public ThreadAsyncPipeline<T, R> addTasks(Map<String, Function<T, R>> taskEntries) {
        Map<String, CompletableFuture<R>> newFutures = taskEntries.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> CompletableFuture.supplyAsync(
                                () -> entry.getValue().apply(inputParameter),
                                threadPoolTaskExecutor
                        ),
                        (existing, future) -> existing,
                        LinkedHashMap::new
                ));
        taskFutures.putAll(newFutures);
        return this;
    }

    /**
     * 등록된 모든 비동기 작업에 예외 처리 함수를 적용
     * @param fn 예외 발생 시 실행 할 함수
     * @return ThreadAsyncPipeline<T, R>
     */
    public ThreadAsyncPipeline<T, R> withExceptionHandler(Function<Throwable, ? extends R> fn) {
        Map<String, CompletableFuture<R>> futures = taskFutures.entrySet().stream().collect(
                Collectors.toMap(
                        Map.Entry::getKey,
                        entry -> entry.getValue().exceptionally(fn),
                        (existing, future) -> existing,
                        LinkedHashMap::new
                )
        );
        taskFutures.putAll(futures);
        return this;
    }

    /**
     * 모든 비동기 작업을 실행하고 결과를 Map으로 반환
     *
     * @return 작업 키와 결과의 매핑
     */
    @SneakyThrows
    public Map<String, R> executeAndGetResults() {
        Map<String, R> stringRMap = CompletableFuture
                .allOf(taskFutures.values().toArray(new CompletableFuture[0]))
                .thenApply(v -> taskFutures.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().join(),
                                (existing, replacement) -> existing,
                                LinkedHashMap::new
                        ))
                ).get();

        clear();
        return stringRMap;
    }

    /**
     * 비동기 작업을 실행하고 결과 리스트 반환 (순서 보장)
     *
     * @return 작업 결과 리스트 (추가된 순서대로)
     */
    public List<R> executeAndGetResultsList() {
        return new ArrayList<>(executeAndGetResults().values());
    }

    /**
     * 특정 작업들만 선택하여 실행
     *
     * @param selectedTaskKeys 실행할 작업 키들
     * @return Map<String, R>
     */
    @SneakyThrows
    public Map<String, R> executeSelectedTasks(Set<String> selectedTaskKeys) {
        Map<String, CompletableFuture<R>> selectedFutures = taskFutures.entrySet().stream()
                .filter(entry -> selectedTaskKeys.contains(entry.getKey()))
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue,
                        (existing, replacement) -> existing,
                        LinkedHashMap::new
                ));

        return CompletableFuture
                .allOf(selectedFutures.values().toArray(new CompletableFuture[0]))
                .thenApply(v -> selectedFutures.entrySet().stream()
                        .collect(Collectors.toMap(
                                Map.Entry::getKey,
                                entry -> entry.getValue().join(),
                                (existing, replacement) -> existing,
                                LinkedHashMap::new
                        )))
                .get();
    }

    /**
     * 현재 등록된 작업 수 반환
     *
     * @return 등록된 작업 수
     */
    public int getTaskCount() {
        return taskFutures.size();
    }

    /**
     * 등록된 모든 작업 키 반환
     *
     * @return 작업 키 집합
     */
    public Set<String> getTaskKeys() {
        return new LinkedHashSet<>(taskFutures.keySet());
    }

    /**
     * 파이프라인 초기화 (모든 작업 제거)
     */
    public void clear() {
        taskFutures.clear();
        inputParameter = null;
    }

    /**
     * 비동기 실행 관련 예외 클래스
     */
    public static class AsyncExecutionException extends RuntimeException {
        public AsyncExecutionException(String message, Throwable cause) {
            super(message, cause);
        }
    }

}
