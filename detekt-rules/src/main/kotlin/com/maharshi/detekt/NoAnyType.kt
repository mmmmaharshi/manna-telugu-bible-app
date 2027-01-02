package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.CodeSmell
import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.Debt
import io.gitlab.arturbosch.detekt.api.Entity
import io.gitlab.arturbosch.detekt.api.Issue
import io.gitlab.arturbosch.detekt.api.Rule
import io.gitlab.arturbosch.detekt.api.Severity
import org.jetbrains.kotlin.psi.KtUserType

class NoAnyType(
    config: Config = Config.empty,
) : Rule(config) {
    override val issue =
        Issue(
            javaClass.simpleName,
            Severity.Defect,
            "Explicit Any/Any? types hide domain types; use a specific type.",
            Debt.TEN_MINS,
        )

    override fun visitUserType(type: KtUserType) {
        super.visitUserType(type)
        if (isKotlinAny(type)) {
            report(CodeSmell(issue, Entity.from(type), issue.description))
        }
    }

    private fun isKotlinAny(type: KtUserType): Boolean =
        type.referencedName == "Any" && (type.qualifier == null || type.qualifier?.text == "kotlin")
}
