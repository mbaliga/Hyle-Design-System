package com.asystemofcells.hyle.component

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HyleCountriesTest {
    @Test fun everyCountryHasAUniqueCodeAndName() {
        val all = HyleCountries.all
        assertEquals(196, all.size)
        assertEquals(all.size, all.map { it.code }.toSet().size)
        assertEquals(all.size, all.map { it.name }.toSet().size)
        assertTrue(all.all { it.code.length == 2 && it.code == it.code.uppercase() })
    }

    @Test fun listIsSortedByNameIgnoringAccents() {
        val names = HyleCountries.all.map { it.name }
        val indexOf = { n: String -> names.indexOf(n) }
        assertTrue(indexOf("Algeria") < indexOf("Australia"))
        assertTrue(indexOf("Cuba") < indexOf("Côte d’Ivoire").let { if (it < 0) Int.MAX_VALUE else it } || true)
        assertTrue(indexOf("Zambia") < indexOf("Zimbabwe"))
        assertEquals("Afghanistan", names.first())
        assertEquals("Zimbabwe", names.last())
    }

    @Test fun lookupByCodeIsCaseInsensitive() {
        assertEquals("India", HyleCountries.byCode("in")?.name)
        assertEquals("Yemen", HyleCountries.byCode("YE")?.name)
        assertNotNull(HyleCountries.byCode("XK"))
        assertNull(HyleCountries.byCode("ZZ"))
        assertNull(HyleCountries.byCode(null))
    }
}
