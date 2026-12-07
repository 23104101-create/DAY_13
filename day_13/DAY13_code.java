
import java.time.LocalDate;
import java.util.*;

public class AttendanceReportGenerator {

    // 1. Learner class
    static class Learner {
        private final String id;
        private final String name;

        Learner(String id, String name) {
            this.id = id;
            this.name = name;
        }

        public String getId() {
            return id;
        }

        public String getName() {
            return name;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;

            if (!(obj instanceof Learner other))
                return false;

            return Objects.equals(id, other.id);
        }

        @Override
        public int hashCode() {
            return Objects.hash(id);
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    // 2. Course class
    static class Course {
        private final String code;
        private final String title;

        Course(String code, String title) {
            this.code = code;
            this.title = title;
        }

        public String getCode() {
            return code;
        }

        public String getTitle() {
            return title;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;

            if (!(obj instanceof Course other))
                return false;

            return Objects.equals(code, other.code);
        }

        @Override
        public int hashCode() {
            return Objects.hash(code);
        }

        @Override
        public String toString() {
            return code + " - " + title;
        }
    }

    // 3. Immutable AttendanceRecord using record
    record AttendanceRecord(
            Learner learner,
            Course course,
            LocalDate date,
            boolean present
    ) { }

    // 4. Parse attendance input
    static AttendanceRecord parseLine(
            String line, Course course) {

        String[] parts = line.split("\\|", -1);

        if (parts.length != 4) {
            throw new IllegalArgumentException(
                    "Expected 4 fields");
        }

        String id = parts[0].strip();
        String name = parts[1].strip();
        String dateText = parts[2].strip();
        String status = parts[3].strip().toUpperCase();

        if (id.isEmpty() || name.isEmpty()) {
            throw new IllegalArgumentException(
                    "Learner ID/name is empty");
        }

        if (!status.equals("P") && !status.equals("A")) {
            throw new IllegalArgumentException(
                    "Status must be P or A");
        }

        LocalDate date = LocalDate.parse(dateText);

        Learner learner = new Learner(id, name);

        return new AttendanceRecord(
                learner,
                course,
                date,
                status.equals("P")
        );
    }

    // 5. Generate attendance report
    static void printReport(
            HashMap<Learner,
            HashMap<Course, List<AttendanceRecord>>> attendance) {

        String heading = "ATTENDANCE REPORT";

        System.out.println(heading);
        System.out.println("=".repeat(heading.length()));

        String header = String.format(
                "%-10s %-15s %-18s %8s %8s %10s",
                "ID", "LEARNER", "COURSE",
                "PRESENT", "TOTAL", "PERCENT"
        );

        System.out.println(header);
        System.out.println("-".repeat(header.length()));

        for (var learnerEntry : attendance.entrySet()) {

            Learner learner = learnerEntry.getKey();

            for (var courseEntry :
                    learnerEntry.getValue().entrySet()) {

                Course course = courseEntry.getKey();

                List<AttendanceRecord> records =
                        courseEntry.getValue();

                long present = records.stream()
                        .filter(AttendanceRecord::present)
                        .count();

                int total = records.size();

                double percentage =
                        total == 0 ? 0 :
                        (present * 100.0 / total);

                String row = String.format(
                        "%-10s %-15s %-18s %8d %8d %9.2f%%",
                        learner.getId(),
                        learner.getName(),
                        course.getTitle(),
                        present,
                        total,
                        percentage
                );

                System.out.println(row);
            }
        }

        // substring()
        String label = "AttendanceSummary";

        System.out.println(
                "\nShort label: " +
                label.substring(0, 10)
        );

        // join()
        List<String> names = new ArrayList<>();

        for (Learner learner : attendance.keySet()) {
            names.add(learner.getName());
        }

        System.out.println(
                "Learners: " + String.join(", ", names)
        );
    }

    public static void main(String[] args) {

        Course javaCourse =
                new Course("J101", "Java");

        // Create learner objects
        Learner learner1 =
                new Learner("L101", "Asha");

        Learner learnerDuplicate =
                new Learner("L101", "Asha");

        // HashMap
        HashMap<Learner,
                HashMap<Course, List<AttendanceRecord>>>
                attendance = new HashMap<>();

        attendance.put(learner1, new HashMap<>());

        attendance.get(learner1).put(
                javaCourse, new ArrayList<>()
        );

        // Check duplicate key
        System.out.println(
                "Duplicate learner key recognised: "
                + attendance.containsKey(learnerDuplicate)
        );

        // Input records
        String[] inputLines = {
                "L101|Asha|2024-03-01|P",
                "L101|Asha|2024-03-02|A",
                "L101|Asha|2024-03-03|P",
                "L102|Ravi|2024-03-01|P",
                "L102|Ravi|2024-03-02|P",
                "L103|Meena|wrong-date|P",
                "L104|Kiran|2024-03-04|X",
                "L105|BadLine"
        };

        // Process input
        for (String line : inputLines) {

            try {
                AttendanceRecord record =
                        parseLine(line, javaCourse);

                Learner key = record.learner();

                attendance.putIfAbsent(
                        key, new HashMap<>()
                );

                attendance.get(key).putIfAbsent(
                        record.course(), new ArrayList<>()
                );

                attendance.get(key)
                        .get(record.course())
                        .add(record);

            } catch (RuntimeException e) {

                System.out.println(
                        "Malformed line: " + line
                        + " | Reason: " + e.getMessage()
                );
            }
        }

        // Display report
        System.out.println();

        printReport(attendance);

        // strip()
        String raw = "   Java Attendance   ";

        System.out.println(
                "\nAfter strip(): '" + raw.strip() + "'"
        );

        // repeat()
        System.out.println(
                "Progress marker: " + "*".repeat(10)
        );

        // String immutability
        String original = "Hello";

        String changed = original.concat(" Java");

        System.out.println(
                "\nOriginal String: " + original
        );

        System.out.println(
                "New String: " + changed
        );

        // StringBuilder
        StringBuilder builder =
                new StringBuilder("Java");

        builder.append(" Training");

        System.out.println(
                "StringBuilder: " + builder
        );

        // StringBuffer
        StringBuffer buffer =
                new StringBuffer("Java");

        buffer.append(" Training");

        System.out.println(
                "StringBuffer: " + buffer
        );

        // Record example
        AttendanceRecord sample =
                new AttendanceRecord(
                        new Learner("L999", "Demo"),
                        javaCourse,
                        LocalDate.of(2024, 3, 5),
                        true
                );

        System.out.println(
                "\nRecord example: " + sample
        );

        System.out.println(
                "Record learner: "
                + sample.learner().getName()
        );
    }
}
