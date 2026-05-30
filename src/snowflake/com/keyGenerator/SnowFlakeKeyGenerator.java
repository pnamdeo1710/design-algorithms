package snowflake.com.keyGenerator;


public class SnowFlakeKeyGenerator {

    private long data_centreId;
    private long machineId;
    private long sequence;
    private long lastTimestamp;
    private static final long seqMask = 4095L;
    private static final long customEpoch = 1288834974657L;

    public synchronized long getId() {

        long timestamp = System.currentTimeMillis();
        if (timestamp < lastTimestamp) {

            // Return exception in case of a time-drift
            throw new RuntimeException("There is a time-drift, Can not generate new Ids");

        } else if (timestamp == lastTimestamp) {

            //Ensure there are no id collisions
            sequence = (sequence + 1 ) & seqMask;

            if (sequence == 0) {
                timestamp = nextTimestamp(timestamp);
            }
        } else {
            sequence = 0L;
        }

        return ((timestamp - customEpoch) << 22) |
                (data_centreId << 17) |
                (machineId << 12) |
                sequence;
    }

    private long nextTimestamp(long timestamp) {

        while (System.currentTimeMillis() <= timestamp);

        return System.currentTimeMillis();
    }
}

