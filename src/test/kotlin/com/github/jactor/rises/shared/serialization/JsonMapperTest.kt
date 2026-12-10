package com.github.jactor.rises.shared.serialization

import assertk.assertThat
import assertk.assertions.isEqualTo
import com.github.jactor.rises.shared.api.BlogDto
import com.github.jactor.rises.shared.api.BlogEntryDto
import com.github.jactor.rises.shared.api.ChangeAddressCommand
import com.github.jactor.rises.shared.api.CreateBlogEntryCommand
import com.github.jactor.rises.shared.api.CreateGuestBookCommand
import com.github.jactor.rises.shared.api.CreateGuestBookEntryCommand
import com.github.jactor.rises.shared.api.CreateUserCommand
import com.github.jactor.rises.shared.api.GuestBookDto
import com.github.jactor.rises.shared.api.GuestBookEntryDto
import com.github.jactor.rises.shared.api.PersistentDto
import com.github.jactor.rises.shared.api.PersonDto
import com.github.jactor.rises.shared.api.UpdateBlogTitleCommand
import com.github.jactor.rises.shared.api.UserDto
import com.github.jactor.rises.shared.api.UserRole
import com.github.jactor.rises.shared.test.roundDownToMinute
import org.junit.jupiter.api.Named
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import java.time.LocalDateTime
import java.util.UUID

class JsonMapperTest {
    @ParameterizedTest
    @MethodSource("initDataForSerialization")
    fun `should serialize and read from json`(
        any: Any,
        clazz: Class<*>,
    ) {
        val json = JsonMapper.objectMapper.writeValueAsString(any)
        val read = JsonMapper.objectMapper.readValue(json, clazz)

        assertThat(read).isEqualTo(any)
    }

    companion object {
        @JvmStatic
        fun initDataForSerialization(): List<Arguments> = listOf(
            CreateUserCommand(
                addressId = UUID.randomUUID(),
                personId = UUID.randomUUID(),
                username = "burn",
                surname = "stakehouse",
                emailAddress = "somewhere@ourt.there.com",
                description = "it is cold outside",
                firstName = "kevin",
                language = "nb",
                addressLine1 = "one street",
                addressLine2 = "on the corner",
                addressLine3 = "by the way",
                zipCode = "12345",
                city = "the big one",
                country = "no",
            ),
            CreateBlogEntryCommand(
                blogId = UUID.randomUUID(),
                creatorName = "me",
                entry = "life is good",
            ),
            CreateGuestBookCommand(
                title = "once upon a time",
                userId = UUID.randomUUID(),
            ),
            CreateGuestBookEntryCommand(
                guestBookId = UUID.randomUUID(),
                creatorName = "visitor",
                entry = "nice place you have here",
            ),
            UpdateBlogTitleCommand(
                blogId = UUID.randomUUID(),
                title = "a new dawn",
            ),
            BlogDto(
                persistentDto = initPersistentDto(),
                title = "my blog",
                userId = UUID.randomUUID(),
            ),
            BlogEntryDto(
                persistentDto = initPersistentDto(),
                blogId = UUID.randomUUID(),
                creatorName = "author",
            ),
            GuestBookDto(
                persistentDto = initPersistentDto(),
                title = "the guest book",
                userId = UUID.randomUUID(),
            ),
            GuestBookEntryDto(
                persistentDto = initPersistentDto(),
                creatorName = "guest",
                entry = "hello world",
                guestBookId = UUID.randomUUID(),
            ),
            UserDto(
                persistentDto = initPersistentDto(),
                emailAddress = "somewhat@strange.com",
                personId = UUID.randomUUID(),
                username = "strangeuser",
                userRole = UserRole.MEMBER,
            ),
            PersonDto(
                persistentDto = initPersistentDto(),
                addressId = UUID.randomUUID(),
                locale = "en",
                firstName = "first",
                surname = "last",
                description = "just a person",
            ),
            ChangeAddressCommand(
                addressId = UUID.randomUUID(),
                addressLine1 = "line 1",
                addressLine2 = "line 2",
                addressLine3 = "line 3",
                zipCode = "zip code",
                city = "city",
                country = "country",
            ),
        ).map { Arguments.of(Named.of(it.javaClass.simpleName, it), it.javaClass) }

        private fun initPersistentDto(): PersistentDto = PersistentDto(
            id = UUID.randomUUID(),
            createdBy = "creator",
            modifiedBy = "modifier",
            timeOfCreation = LocalDateTime.now().roundDownToMinute(),
            timeOfModification = LocalDateTime.now().roundDownToMinute(),
        )
    }
}
