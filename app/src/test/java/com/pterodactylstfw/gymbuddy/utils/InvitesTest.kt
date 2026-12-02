package com.pterodactylstfw.gymbuddy.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class InvitesTest {
    @Test fun readsInviterFromReferrer() {
        assertEquals("abc123XYZ", Invites.parseInviter("invite=abc123XYZ"))
        assertEquals("u1", Invites.parseInviter("utm_source=x&invite=u1"))
    }

    @Test fun ignoresOrganicAndBadIds() {
        assertNull(Invites.parseInviter("utm_source=google-play&utm_medium=organic"))
        assertNull(Invites.parseInviter("invite="))
        assertNull(Invites.parseInviter("invite=../../evil"))
    }
}
