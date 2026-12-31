package xyz.hvdw.speedalert

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class GoongTest {
    private fun parse(json: String, directed: Boolean = true) =
        parseGoong(json, directed, 21.030552, 105.801063)

    @Test fun directedMatch() {
        assertEquals(60, parse("""{"latitude":21.030470,"longitude":105.801171,"max_speed":60}"""))
    }

    @Test fun unknownHeadingRequiresAgreement() {
        assertEquals(50, parse("""{"max_speed":50,"re_speed":50}""", false))
        assertNull(parse("""{"max_speed":50,"re_speed":60}""", false))
        assertNull(parse("""{"max_speed":50}""", false))
    }

    @Test fun rejectDistantAndInvalidMatches() {
        assertNull(parse("""{"latitude":21.04,"longitude":105.801171,"max_speed":90}"""))
        for (body in listOf("invalid", "{}", """{"error":"quota"}""",
            """{"max_speed":0}""", """{"max_speed":130}""", """{"max_speed":4.5}""")) {
            assertNull(parse(body))
        }
    }
}
