package qr.payment.config.redis;

import lombok.extern.slf4j.Slf4j;
import net.jpountz.lz4.LZ4BlockInputStream;
import net.jpountz.lz4.LZ4BlockOutputStream;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.data.redis.serializer.SerializationException;
import qr.payment.application.events.EventWrapper;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

@Slf4j
public class Lz4RedisSerializer implements RedisSerializer<Object> {
    // 내부적으로 실제 (역)직렬화를 수행할 Serializer (JSON 변환기)
    private final RedisSerializer<Object> innerSerializer;
    // 기본값으로 Jackson JSON Serializer 를 사용
    public Lz4RedisSerializer() {
        this.innerSerializer = new GenericJackson2JsonRedisSerializer();
    }
    // 생성자를 통해 다른 Serializer 를 주입받을 수도 있음
    public Lz4RedisSerializer(RedisSerializer<Object> innerSerializer) {
        this.innerSerializer = innerSerializer;
    }

    @Override
    public byte[] serialize(Object object) throws SerializationException {
        if (object == null) {
            return new byte[0];
        }
        log.info(">>>>> LZ4-SERIALIZER IS EXECUTING FOR OBJECT: {} <<<<<", object.getClass().getSimpleName());
        try {
            // 1. 객체를 JSON 바이트 배열로 변환
            byte[] rawBytes = innerSerializer.serialize(object);
            // 2. LZ4를 이용해 JSON 바이트 배열을 압축
            ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
            LZ4BlockOutputStream lz4Stream = new LZ4BlockOutputStream(byteStream);
            lz4Stream.write(rawBytes);
            lz4Stream.close();
            return byteStream.toByteArray();
        } catch (IOException e) {
            throw new SerializationException("Could not lz4 serialize", e);
        }
    }

    @Override
    public Object deserialize(byte[] bytes) throws SerializationException {
        log.info(">>>>> LZ4-DESERIALIZER IS EXECUTING <<<<<");
        if (bytes == null || bytes.length == 0) {
            return null;
        }
        try {
            // 1. LZ4를 이용해 압축된 바이트 배열을 원본(JSON)으로 압축 해제
            ByteArrayInputStream byteStream = new ByteArrayInputStream(bytes);
            LZ4BlockInputStream lz4Stream = new LZ4BlockInputStream(byteStream);
            byte[] decompressedBytes = lz4Stream.readAllBytes();
            lz4Stream.close();
            // 2. JSON 바이트 배열을 다시 객체로 변환
            return innerSerializer.deserialize(decompressedBytes);
        } catch (IOException e) {
            throw new SerializationException("Could not lz4 deserialize", e);
        }
    }
}
