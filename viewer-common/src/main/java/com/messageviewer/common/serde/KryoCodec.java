package com.messageviewer.common.serde;

import com.esotericsoftware.kryo.Kryo;
import com.esotericsoftware.kryo.io.Input;
import com.esotericsoftware.kryo.io.Output;
import com.messageviewer.common.command.CommandType;
import com.messageviewer.common.message.BaseMessage;
import com.messageviewer.common.message.SampleOrderMessage;
import com.messageviewer.common.message.SampleUserMessage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class KryoCodec {

    private static final ThreadLocal<Kryo> KRYO_POOL = ThreadLocal.withInitial(() -> {
        Kryo kryo = new Kryo();
        kryo.setRegistrationRequired(false);
        registerDefaultClasses(kryo);
        return kryo;
    });

    private static final List<Class<?>> additionalClasses = new ArrayList<>();

    private static void registerDefaultClasses(Kryo kryo) {
        kryo.register(CommandType.class, 10);
        kryo.register(Instant.class, 11);
        kryo.register(SampleOrderMessage.class, 20);
        kryo.register(SampleUserMessage.class, 21);

        for (Class<?> clazz : additionalClasses) {
            kryo.register(clazz);
        }
    }

    public static void registerClass(Class<?> clazz) {
        additionalClasses.add(clazz);
    }

    public byte[] serialize(Object obj) {
        Kryo kryo = KRYO_POOL.get();
        ByteArrayOutputStream baos = new ByteArrayOutputStream(256);
        try (Output output = new Output(baos)) {
            kryo.writeClassAndObject(output, obj);
        }
        return baos.toByteArray();
    }

    public Object deserialize(byte[] data) {
        Kryo kryo = KRYO_POOL.get();
        try (Input input = new Input(new ByteArrayInputStream(data))) {
            return kryo.readClassAndObject(input);
        }
    }

    public <T> T deserialize(byte[] data, Class<T> type) {
        Kryo kryo = KRYO_POOL.get();
        try (Input input = new Input(new ByteArrayInputStream(data))) {
            return kryo.readObject(input, type);
        }
    }
}
