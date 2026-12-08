package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.exceptions.MyException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class MyDictionaryTest {

    @Test
    void testPutAndLookup() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("x", 10);
        dict.put("y", 20);

        assertEquals(10, dict.lookup("x"));
        assertEquals(20, dict.lookup("y"));
    }

    @Test
    void testUpdate() throws ADTException {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("x", 10);
        dict.update("x", 50);

        assertEquals(50, dict.lookup("x"));
    }

    @Test
    void testIsDefined() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertFalse(dict.isDefined("x"));

        dict.put("x", 10);

        assertTrue(dict.isDefined("x"));
    }

    @Test
    void testMissingKey() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertThrows(
                ADTException.class,
                () -> dict.lookup("missing")
        );
    }

    @Test
    void testUpdateMissingKey() {
        IDictionary<String, Integer> dict = new MyDictionary<>();

        assertThrows(
                ADTException.class,
                () -> dict.update("missing", 20)
        );
    }

    @Test
    void testRemove() throws ADTException{
        IDictionary<String, Integer> dict = new MyDictionary<>();

        dict.put("x", 10);
        dict.remove("x");

        assertFalse(dict.isDefined("x"));
    }

    @Test
    void copyReturnsDifferentDictionary() {
        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("x", 10);

        IDictionary<String, Integer> copy = original.copy();

        assertNotSame(original, copy);
    }

    @Test
    void copyPreservesEntries() throws MyException {
        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("x", 10);
        original.put("y", 20);

        IDictionary<String, Integer> copy = original.copy();

        assertEquals(10, copy.lookup("x"));
        assertEquals(20, copy.lookup("y"));
    }

    @Test
    void modifyingCopyDoesNotAffectOriginal() throws MyException {
        IDictionary<String, Integer> original = new MyDictionary<>();

        original.put("x", 10);

        IDictionary<String, Integer> copy = original.copy();

        copy.put("x", 99);

        assertEquals(10, original.lookup("x"));
        assertEquals(99, copy.lookup("x"));
    }
}
