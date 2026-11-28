package com.example.campus_bike_rack_locator;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RackStatusTest {

    @Test
    public void fromKey_knownKeys_returnMatchingStatus() {
        for (RackStatus status : RackStatus.values()) {
            assertSame(status, RackStatus.fromKey(status.key));
        }
    }

    @Test
    public void fromKey_nullOrUnknown_returnsNull() {
        assertNull(RackStatus.fromKey(null));
        assertNull(RackStatus.fromKey(""));
        assertNull(RackStatus.fromKey("partially_full")); // old mockup wording
        assertNull(RackStatus.fromKey("FULL"));           // keys are case-sensitive
    }

    /** These keys are what Firestore stores and what validLevel() in firestore.rules accepts. */
    @Test
    public void keys_matchTheFirestoreRules() {
        List<String> keys = new ArrayList<>();
        for (RackStatus status : RackStatus.values()) keys.add(status.key);
        assertEquals(Arrays.asList("empty", "low", "half", "nearly_full", "full"), keys);
    }

    @Test
    public void next_movesUpOneLevel_andStopsAtFull() {
        assertSame(RackStatus.LOW, RackStatus.EMPTY.next());
        assertSame(RackStatus.FULL, RackStatus.NEARLY_FULL.next());
        assertSame(RackStatus.FULL, RackStatus.FULL.next());
    }

    @Test
    public void previous_movesDownOneLevel_andStopsAtEmpty() {
        assertSame(RackStatus.NEARLY_FULL, RackStatus.FULL.previous());
        assertSame(RackStatus.EMPTY, RackStatus.LOW.previous());
        assertSame(RackStatus.EMPTY, RackStatus.EMPTY.previous());
    }

    @Test
    public void progress_increasesWithOccupancy_andEndsAt100() {
        RackStatus[] all = RackStatus.values();
        for (int i = 1; i < all.length; i++) {
            assertTrue(all[i].progress > all[i - 1].progress);
        }
        assertEquals(100, all[all.length - 1].progress);
    }

    @Test
    public void labels_areNonEmptyAndUnique() {
        Set<String> labels = new HashSet<>();
        for (RackStatus status : RackStatus.values()) {
            assertTrue(!status.label.trim().isEmpty());
            labels.add(status.label);
        }
        assertEquals(RackStatus.values().length, labels.size());
    }

    @Test
    public void colors_areDistinct_andDifferentFromNoDataGray() {
        Set<Integer> colors = new HashSet<>();
        for (RackStatus status : RackStatus.values()) {
            colors.add(status.color);
            assertNotEquals(RackStatus.NO_DATA_COLOR, status.color);
        }
        assertEquals(RackStatus.values().length, colors.size());
    }
}