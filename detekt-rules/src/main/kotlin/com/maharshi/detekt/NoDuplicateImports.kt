package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtFile

class NoDuplicateImports(
    config: Config = Config.empty,
) : Rule(config) {
    override val issue =
        Issue(
            javaClass.simpleName,
            Severity.Defect,
            "Remove duplicate imports.",
            Debt.FIVE_MINS,
        )

    override fun visitKtFile(file: KtFile) {
        super.visitKtFile(file)
        val seen = mutableSetOf<String>()
        file.importDirectives.forEach { directive ->
            val path = directive.importPath?.pathStr ?: return@forEach
            if (!seen.add(path)) {
                report(CodeSmell(issue, Entity.from(directive), "Duplicate import: $path"))
            }
        }
    }
}
