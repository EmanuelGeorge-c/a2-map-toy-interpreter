package interpreter.model.adt;

import interpreter.exceptions.ADTException;
import interpreter.model.PrgState;
import interpreter.model.stmt.NopStmt;
import interpreter.model.value.IntValue;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MyHeapTest {

    @Test
    void allocateGeneratesSequentialAddressesStartingAtOne() throws ADTException {
        IHeap heap = new MyHeap();

        int a1 = heap.allocate(new IntValue(10));
        int a2 = heap.allocate(new IntValue(20));
        int a3 = heap.allocate(new IntValue(30));

        assertEquals(1, a1);
        assertEquals(2, a2);
        assertEquals(3, a3);
        assertEquals(new IntValue(10), heap.get(1));
        assertEquals(new IntValue(20), heap.get(2));
        assertEquals(new IntValue(30), heap.get(3));
        assertTrue(heap.isDefined(2));
        assertFalse(heap.isDefined(0));
    }

    @Test
    void getAndUpdateMissingAddressThrowADTException() {
        IHeap heap = new MyHeap();
        heap.allocate(new IntValue(10));

        assertThrows(ADTException.class, () -> heap.get(0));
        assertThrows(ADTException.class, () -> heap.get(99));
        assertThrows(ADTException.class, () -> heap.update(99, new IntValue(50)));
    }

    @Test
    void updateExistingAddressChangesValue() throws ADTException {
        IHeap heap = new MyHeap();
        int addr = heap.allocate(new IntValue(10));

        heap.update(addr, new IntValue(99));
        assertEquals(new IntValue(99), heap.get(addr));
    }

    @Test
    void prgStateLogIncludesSortedHeapSection() {
        PrgState state = PrgState.of(new NopStmt());
        state.getHeap().allocate(new IntValue(100));
        state.getHeap().allocate(new IntValue(200));

        String log = state.toLogString();
        assertTrue(log.contains("Heap:\n1 --> 100\n2 --> 200\n"));
    }
}