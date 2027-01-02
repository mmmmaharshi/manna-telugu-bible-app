package com.maharshi.detekt

import io.gitlab.arturbosch.detekt.api.Config
import io.gitlab.arturbosch.detekt.api.RuleSet
import io.gitlab.arturbosch.detekt.api.RuleSetProvider

class CloudflareRuleSetProvider : RuleSetProvider {
    override val ruleSetId: String = "cloudflare"

    override fun instance(config: Config): RuleSet =
        RuleSet(
            ruleSetId,
            listOf(
                NoAnyType(config),
                NoFilterMapPipeline(config),
                NoDuplicateImports(config),
                NoReflection(config),
                NoEmptyInterface(config),
            ),
        )
}
