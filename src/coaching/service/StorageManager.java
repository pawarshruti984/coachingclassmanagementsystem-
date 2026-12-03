package coaching.service;

import java.io.*;

public class StorageManager {

    private static final String DATA_FILE = "coaching-data.dat";

    public static class SavedData implements Serializable {
        private static final long serialVersionUID = 1L;

        private final Object students;
        private final Object feeRecords;
        private final Object admissionClasses;

        public SavedData(Object students, Object feeRecords,
                         Object admissionClasses) {
            this.students = students;
            this.feeRecords = feeRecords;
            this.admissionClasses = admissionClasses;
        }

        @SuppressWarnings("unchecked")
        public <T> T getStudents() {
            return (T) students;
        }

        @SuppressWarnings("unchecked")
        public <T> T getFeeRecords() {
            return (T) feeRecords;
        }

        @SuppressWarnings("unchecked")
        public <T> T getAdmissionClasses() {
            return (T) admissionClasses;
        }
    }

    public static void save(SavedData data) {
        try (ObjectOutputStream out = new ObjectOutputStream(
                new FileOutputStream(DATA_FILE))) {
            out.writeObject(data);
        } catch (IOException e) {
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    public static SavedData load() {
        File file = new File(DATA_FILE);

        if (!file.exists()) {
            return null;
        }

        try (ObjectInputStream in = new ObjectInputStream(
                new FileInputStream(file))) {
            return (SavedData) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
            return null;
        }
    }
}