import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class LabTestRunner {

    private static int passed;
    private static int failed;
    private static final List<String> failures = new ArrayList<>();

    public static void main(String[] args) {
        requireAssertionsEnabled();

        run("empty input", LabTestRunner::testEmptyInput);
        run("single item", LabTestRunner::testSingleItem);
        run("already sorted", LabTestRunner::testAlreadySorted);
        run("reverse sorted", LabTestRunner::testReverseSorted);
        run("duplicates", LabTestRunner::testDuplicates);
        run("stable ties (student grades)", LabTestRunner::testStableTiesForStudentGrades);

        report();
        if (failed > 0) {
            System.exit(1);
        }
    }

    private static void requireAssertionsEnabled() {
        if (!LabTestRunner.class.desiredAssertionStatus()) {
            System.err.println("Assertions disabled. Run: java -ea -cp out LabTestRunner");
            System.exit(2);
        }
    }

    private static void testEmptyInput() {
        int[] bubble = new int[0];
        BasicSorts.resetStats();
        BasicSorts.bubble(bubble);
        assertArrayEquals(new int[0], bubble, "bubble empty result");
        assertEquals(0, BasicSorts.getComparisons(), "bubble empty comparisons");
        assertEquals(0, BasicSorts.getSwaps(), "bubble empty swaps");
        assertEquals(0, BasicSorts.getWrites(), "bubble empty writes");

        int[] selection = new int[0];
        BasicSorts.resetStats();
        BasicSorts.selection(selection);
        assertArrayEquals(new int[0], selection, "selection empty result");
        assertEquals(0, BasicSorts.getComparisons(), "selection empty comparisons");

        int[] insertion = new int[0];
        BasicSorts.resetStats();
        BasicSorts.insertion(insertion);
        assertArrayEquals(new int[0], insertion, "insertion empty result");
        assertEquals(0, BasicSorts.getComparisons(), "insertion empty comparisons");
    }

    private static void testSingleItem() {
        int[] bubble = {42};
        BasicSorts.resetStats();
        BasicSorts.bubble(bubble);
        assertArrayEquals(new int[]{42}, bubble, "bubble single item result");
        assertEquals(0, BasicSorts.getComparisons(), "bubble single item comparisons");
        assertEquals(0, BasicSorts.getSwaps(), "bubble single item swaps");

        int[] selection = {42};
        BasicSorts.resetStats();
        BasicSorts.selection(selection);
        assertArrayEquals(new int[]{42}, selection, "selection single item result");
        assertEquals(0, BasicSorts.getComparisons(), "selection single item comparisons");

        int[] insertion = {42};
        BasicSorts.resetStats();
        BasicSorts.insertion(insertion);
        assertArrayEquals(new int[]{42}, insertion, "insertion single item result");
        assertEquals(0, BasicSorts.getComparisons(), "insertion single item comparisons");
    }

    private static void testAlreadySorted() {
        int[] bubble = {1, 2, 3, 4, 5};
        BasicSorts.resetStats();
        BasicSorts.bubble(bubble);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, bubble, "bubble already sorted result");
        assertEquals(4, BasicSorts.getComparisons(), "bubble already sorted comparisons (n-1, early exit)");
        assertEquals(0, BasicSorts.getSwaps(), "bubble already sorted swaps");
        assertEquals(0, BasicSorts.getWrites(), "bubble already sorted writes");

        int[] selection = {1, 2, 3, 4, 5};
        BasicSorts.resetStats();
        BasicSorts.selection(selection);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, selection, "selection already sorted result");
        assertEquals(10, BasicSorts.getComparisons(), "selection already sorted comparisons (n(n-1)/2)");
        assertEquals(0, BasicSorts.getSwaps(), "selection already sorted swaps");

        int[] insertion = {1, 2, 3, 4, 5};
        BasicSorts.resetStats();
        BasicSorts.insertion(insertion);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, insertion, "insertion already sorted result");
        assertEquals(4, BasicSorts.getComparisons(), "insertion already sorted comparisons (n-1)");
    }

    private static void testReverseSorted() {
        int[] bubble = {5, 4, 3, 2, 1};
        BasicSorts.resetStats();
        BasicSorts.bubble(bubble);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, bubble, "bubble reverse sorted result");
        assertEquals(10, BasicSorts.getComparisons(), "bubble reverse comparisons (n(n-1)/2)");
        assertEquals(10, BasicSorts.getSwaps(), "bubble reverse swaps (n(n-1)/2)");
        assertEquals(30, BasicSorts.getWrites(), "bubble reverse writes (3 per swap)");

        int[] selection = {5, 4, 3, 2, 1};
        BasicSorts.resetStats();
        BasicSorts.selection(selection);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, selection, "selection reverse sorted result");
        assertEquals(10, BasicSorts.getComparisons(), "selection reverse comparisons (n(n-1)/2)");

        int[] insertion = {5, 4, 3, 2, 1};
        BasicSorts.resetStats();
        BasicSorts.insertion(insertion);
        assertArrayEquals(new int[]{1, 2, 3, 4, 5}, insertion, "insertion reverse sorted result");
        assertEquals(10, BasicSorts.getComparisons(), "insertion reverse comparisons (n(n-1)/2)");
    }

    private static void testDuplicates() {
        int[] bubble = {3, 1, 2, 3, 1, 2};
        BasicSorts.resetStats();
        BasicSorts.bubble(bubble);
        assertArrayEquals(new int[]{1, 1, 2, 2, 3, 3}, bubble, "bubble duplicates result");

        int[] selection = {3, 1, 2, 3, 1, 2};
        BasicSorts.resetStats();
        BasicSorts.selection(selection);
        assertArrayEquals(new int[]{1, 1, 2, 2, 3, 3}, selection, "selection duplicates result");

        int[] insertion = {3, 1, 2, 3, 1, 2};
        BasicSorts.resetStats();
        BasicSorts.insertion(insertion);
        assertArrayEquals(new int[]{1, 1, 2, 2, 3, 3}, insertion, "insertion duplicates result");

        int[] allEqual = {5, 5, 5, 5};
        BasicSorts.resetStats();
        BasicSorts.bubble(allEqual);
        assertArrayEquals(new int[]{5, 5, 5, 5}, allEqual, "bubble all-equal result");
    }

    private static void testStableTiesForStudentGrades() {
        String[] names = {"Alice", "Bob", "Carol", "Dave", "Eve"};
        int[] grades = {90, 85, 90, 85, 90};
        int[] expectedGrades = {85, 85, 90, 90, 90};
        String[] expectedNames = {"Bob", "Dave", "Alice", "Carol", "Eve"};

        Student[] bubble = makeStudents(names, grades);
        BasicSorts.resetStats();
        BasicSorts.bubbleByGrade(bubble);
        assertIntArrayEquals(expectedGrades, gradesOf(bubble), "bubbleByGrade stable grades");
        assertStringArrayEquals(expectedNames, namesOf(bubble), "bubbleByGrade stable names");

        Student[] insertion = makeStudents(names, grades);
        BasicSorts.resetStats();
        BasicSorts.insertionByGrade(insertion);
        assertIntArrayEquals(expectedGrades, gradesOf(insertion), "insertionByGrade stable grades");
        assertStringArrayEquals(expectedNames, namesOf(insertion), "insertionByGrade stable names");

        Student[] selection = makeStudents(new String[]{"B", "A", "C"}, new int[]{2, 2, 1});
        BasicSorts.resetStats();
        BasicSorts.selectionByGrade(selection);
        assertIntArrayEquals(new int[]{1, 2, 2}, gradesOf(selection), "selectionByGrade grades");
        assertStringArrayEquals(new String[]{"C", "A", "B"}, namesOf(selection),
                "selectionByGrade swap variant is expected to reorder equal-grade ties");
    }

    private static Student[] makeStudents(String[] names, int[] grades) {
        Student[] out = new Student[names.length];
        for (int i = 0; i < names.length; i++) {
            out[i] = new Student(names[i], grades[i]);
        }
        return out;
    }

    private static String[] namesOf(Student[] students) {
        String[] out = new String[students.length];
        for (int i = 0; i < students.length; i++) {
            out[i] = students[i].getName();
        }
        return out;
    }

    private static int[] gradesOf(Student[] students) {
        int[] out = new int[students.length];
        for (int i = 0; i < students.length; i++) {
            out[i] = students[i].getGrade();
        }
        return out;
    }

    private static void run(String name, Runnable test) {
        try {
            test.run();
            passed++;
            System.out.println("PASS " + name);
        } catch (AssertionError | RuntimeException e) {
            failed++;
            String detail = e.getMessage();
            String line = name + (detail == null ? " (" + e.getClass().getSimpleName() + ")" : ": " + detail);
            failures.add(line);
            System.out.println("FAIL " + line);
        }
    }

    private static void assertEquals(int expected, int actual, String msg) {
        assert expected == actual : msg + " expected=" + expected + " actual=" + actual;
    }

    private static void assertArrayEquals(int[] expected, int[] actual, String msg) {
        assert Arrays.equals(expected, actual)
                : msg + " expected=" + Arrays.toString(expected) + " actual=" + Arrays.toString(actual);
    }

    private static void assertIntArrayEquals(int[] expected, int[] actual, String msg) {
        assertArrayEquals(expected, actual, msg);
    }

    private static void assertStringArrayEquals(String[] expected, String[] actual, String msg) {
        assert Arrays.equals(expected, actual)
                : msg + " expected=" + Arrays.toString(expected) + " actual=" + Arrays.toString(actual);
    }

    private static void report() {
        System.out.println();
        System.out.println("Passed: " + passed + ", Failed: " + failed);
        if (!failures.isEmpty()) {
            System.out.println("Failures:");
            for (String failure : failures) {
                System.out.println(" - " + failure);
            }
        }
    }
}
