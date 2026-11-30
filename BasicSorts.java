public class BasicSorts {

    private static int comparisons;
    private static int swaps;
    private static int writes;

    private BasicSorts() {
    }

    public static void resetStats() {
        comparisons = 0;
        swaps = 0;
        writes = 0;
    }

    public static int getComparisons() {
        return comparisons;
    }

    public static int getSwaps() {
        return swaps;
    }

    public static int getWrites() {
        return writes;
    }

    public static void bubble(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                comparisons++;
                if (a[j] > a[j + 1]) {
                    int temp = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = temp;
                    swaps++;
                    writes += 3;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void selection(int[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                comparisons++;
                if (a[j] < a[min]) {
                    min = j;
                }
            }
            if (min != i) {
                int temp = a[i];
                a[i] = a[min];
                a[min] = temp;
                swaps++;
                writes += 3;
            }
        }
    }

    public static void insertion(int[] a) {
        for (int i = 1; i < a.length; i++) {
            int key = a[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (a[j] > key) {
                    a[j + 1] = a[j];
                    writes++;
                    j--;
                } else {
                    break;
                }
            }
            a[j + 1] = key;
            writes++;
        }
    }

    public static void bubbleByGrade(Student[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                comparisons++;
                if (a[j].getGrade() > a[j + 1].getGrade()) {
                    Student temp = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = temp;
                    swaps++;
                    writes += 3;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void selectionByGrade(Student[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                comparisons++;
                if (a[j].getGrade() < a[min].getGrade()) {
                    min = j;
                }
            }
            if (min != i) {
                Student temp = a[i];
                a[i] = a[min];
                a[min] = temp;
                swaps++;
                writes += 3;
            }
        }
    }

    public static void insertionByGrade(Student[] a) {
        for (int i = 1; i < a.length; i++) {
            Student key = a[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (a[j].getGrade() > key.getGrade()) {
                    a[j + 1] = a[j];
                    writes++;
                    j--;
                } else {
                    break;
                }
            }
            a[j + 1] = key;
            writes++;
        }
    }

    public static void bubbleByName(Student[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < a.length - 1 - i; j++) {
                comparisons++;
                if (a[j].getName().compareTo(a[j + 1].getName()) > 0) {
                    Student temp = a[j];
                    a[j] = a[j + 1];
                    a[j + 1] = temp;
                    swaps++;
                    writes += 3;
                    swapped = true;
                }
            }
            if (!swapped) {
                break;
            }
        }
    }

    public static void selectionByName(Student[] a) {
        for (int i = 0; i < a.length - 1; i++) {
            int min = i;
            for (int j = i + 1; j < a.length; j++) {
                comparisons++;
                if (a[j].getName().compareTo(a[min].getName()) < 0) {
                    min = j;
                }
            }
            if (min != i) {
                Student temp = a[i];
                a[i] = a[min];
                a[min] = temp;
                swaps++;
                writes += 3;
            }
        }
    }

    public static void insertionByName(Student[] a) {
        for (int i = 1; i < a.length; i++) {
            Student key = a[i];
            int j = i - 1;
            while (j >= 0) {
                comparisons++;
                if (a[j].getName().compareTo(key.getName()) > 0) {
                    a[j + 1] = a[j];
                    writes++;
                    j--;
                } else {
                    break;
                }
            }
            a[j + 1] = key;
            writes++;
        }
    }
}
