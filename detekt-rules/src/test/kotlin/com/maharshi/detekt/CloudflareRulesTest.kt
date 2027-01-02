package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.test.lint
import org.junit.Assert.assertEquals
import org.junit.Test

class CloudflareRulesTest {
    @Test
    fun reportsExplicitAnyTypes() {
        val findings = NoAnyType().lint("fun read(value: Any?): Any = value as Any")
        assertEquals(3, findings.size)
    }

    @Test
    fun allowsConcreteTypesAndAnyConstructor() {
        val findings = NoAnyType().lint("fun lock(): Any = Any()")
        assertEquals(1, findings.size)
        assertEquals(0, NoAnyType().lint("fun read(value: String): Int = value.length").size)
    }

    @Test
    fun reportsEagerFilterMapChain() {
        val findings = NoFilterMapPipeline().lint("fun names(values: List<Int>) = values.filter { it > 0 }.map { it.toString() }")
        assertEquals(1, findings.size)
    }

    @Test
    fun allowsLazyFilterMapChain() {
        val findings =
            NoFilterMapPipeline()
                .lint("fun names(values: List<Int>) = values.asSequence().filter { it > 0 }.map { it.toString() }")
        assertEquals(0, findings.size)
    }

    @Test
    fun reportsDuplicateImports() {
        val findings =
            NoDuplicateImports()
                .lint(
                    """
                    import java.io.File
                    import java.io.File
                    """.trimIndent(),
                )
        assertEquals(1, findings.size)
    }

    @Test
    fun reportsQualifiedReflection() {
        val findings = NoReflection().lint("fun read() = java.lang.reflect.Array.get(null, 0)")
        assertEquals(1, findings.size)
    }

    @Test
    fun reportsEmptyInterfaces() {
        val findings = NoEmptyInterface().lint("interface Marker")
        assertEquals(1, findings.size)
    }

    @Test
    fun allowsSealedMarkerInterfaces() {
        val findings = NoEmptyInterface().lint("sealed interface Group")
        assertEquals(0, findings.size)
    }
}
