package com.monetcarlos.monetsu.manager

import org.junit.Assert.assertEquals
import org.junit.Test

class ServiceSubjectGenderTest {
    @Test fun onlyTwoGenderChoicesAndUnsetInAllLanguages() {
        assertEquals(listOf(ServiceSubjectGender.FEMALE, ServiceSubjectGender.MALE, ServiceSubjectGender.UNSET),
            ServiceSubjectGender.entries)
    }

    @Test fun previousStoredValuesResolveToUnset() {
        for (value in listOf("INTERSEX", "OTHER", null, "UNKNOWN")) {
            assertEquals(value, ServiceSubjectGender.UNSET, ServiceSubjectGender.fromStored(value))
        }
    }

    @Test fun currentStoredValuesRetained() {
        for (gender in ServiceSubjectGender.entries) {
            assertEquals(gender, ServiceSubjectGender.fromStored(gender.name))
        }
    }
}
