package ma.enset.analyticsservice.services;

import org.apache.kafka.common.serialization.Deserializer;
import org.apache.kafka.common.serialization.Serde;
import org.apache.kafka.common.serialization.Serializer;

import java.nio.ByteBuffer;

public class CustomDoubleArraySerde implements Serde<double[]> {

    @Override
    public Serializer<double[]> serializer() {
        return (topic, data) -> {
            if (data == null) return null;
            ByteBuffer buffer = ByteBuffer.allocate(Double.BYTES * data.length);
            for (double d : data) {
                buffer.putDouble(d);
            }
            return buffer.array();
        };
    }

    @Override
    public Deserializer<double[]> deserializer() {
        return (topic, bytes) -> {
            if (bytes == null || bytes.length == 0) return new double[]{0.0, 0.0};
            ByteBuffer buffer = ByteBuffer.wrap(bytes);
            int size = bytes.length / Double.BYTES;
            double[] result = new double[size];
            for (int i = 0; i < size; i++) {
                result[i] = buffer.getDouble();
            }
            return result;
        };
    }
}
