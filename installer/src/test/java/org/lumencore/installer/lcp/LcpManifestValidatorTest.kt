package org.lumencore.installer.lcp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LcpManifestValidatorTest {
    private val validManifest = """
        {
          "format": "LCP",
          "format_version": "1.0",
          "package_id": "org.example.demo",
          "name": "Demo",
          "version": "1.0.0",
          "type": "LCP-APP",
          "min_platform": "1.0",
          "architectures": ["arm64-v8a"],
          "dependencies": [],
          "permissions": [],
          "publisher": {
            "key_id": "sha256:example",
            "name": "Example"
          },
          "signature_required": true
        }
    """.trimIndent()

    @Test
    fun acceptsWellFormedManifest() {
        assertTrue(LcpManifestValidator.validate(validManifest).isValid)
    }

    @Test
    fun rejectsUnsupportedFormatVersion() {
        val changed = validManifest.replace("\"format_version\": \"1.0\"", "\"format_version\": \"9.0\"")
        assertFalse(LcpManifestValidator.validate(changed).isValid)
    }

    @Test
    fun rejectsMissingSignatureRequirement() {
        val changed = validManifest.replace("\"signature_required\": true", "\"signature_required\": false")
        assertFalse(LcpManifestValidator.validate(changed).isValid)
    }
}
