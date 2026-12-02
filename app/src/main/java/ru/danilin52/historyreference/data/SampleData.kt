package ru.danilin52.historyreference.data

import android.content.Context
import ru.danilin52.historyreference.R

object SampleData {

    fun events(context: Context): List<HistoricalEvent> = listOf(
        HistoricalEvent(
            id = 1,
            date = "1240-07-15",
            title = context.getString(R.string.sample_event_neva_title),
            description = context.getString(R.string.sample_event_neva_description),
            category = EventCategory.WAR,
            place = context.getString(R.string.sample_event_neva_place),
            importance = 8,
            imageUrl = null
        ),
        HistoricalEvent(
            id = 2,
            date = "1380-09-08",
            title = context.getString(R.string.sample_event_kulikovo_title),
            description = context.getString(R.string.sample_event_kulikovo_description),
            category = EventCategory.WAR,
            place = context.getString(R.string.sample_event_kulikovo_place),
            importance = 10,
            imageUrl = null
        ),
        HistoricalEvent(
            id = 3,
            date = "1869-03-06",
            title = context.getString(R.string.sample_event_mendeleev_title),
            description = context.getString(R.string.sample_event_mendeleev_description),
            category = EventCategory.SCIENCE,
            place = context.getString(R.string.sample_event_mendeleev_place),
            importance = 9,
            imageUrl = null
        ),
        HistoricalEvent(
            id = 4,
            date = "1961-04-12",
            title = context.getString(R.string.sample_event_gagarin_title),
            description = context.getString(R.string.sample_event_gagarin_description),
            category = EventCategory.SCIENCE,
            place = context.getString(R.string.sample_event_gagarin_place),
            importance = 10,
            imageUrl = null
        ),
        HistoricalEvent(
            id = 5,
            date = "1812-09-07",
            title = context.getString(R.string.sample_event_borodino_title),
            description = context.getString(R.string.sample_event_borodino_description),
            category = EventCategory.WAR,
            place = context.getString(R.string.sample_event_borodino_place),
            importance = 9,
            imageUrl = null
        )
    )

    fun persons(context: Context): List<Person> = listOf(
        Person(
            id = 1,
            name = context.getString(R.string.sample_person_nevsky_name),
            birthYear = 1221,
            deathYear = 1263,
            biography = context.getString(R.string.sample_person_nevsky_biography),
            portraitUrl = null,
            occupation = context.getString(R.string.sample_person_nevsky_occupation)
        ),
        Person(
            id = 2,
            name = context.getString(R.string.sample_person_donskoy_name),
            birthYear = 1350,
            deathYear = 1389,
            biography = context.getString(R.string.sample_person_donskoy_biography),
            portraitUrl = null,
            occupation = context.getString(R.string.sample_person_donskoy_occupation)
        ),
        Person(
            id = 3,
            name = context.getString(R.string.sample_person_mendeleev_name),
            birthYear = 1834,
            deathYear = 1907,
            biography = context.getString(R.string.sample_person_mendeleev_biography),
            portraitUrl = null,
            occupation = context.getString(R.string.sample_person_mendeleev_occupation)
        ),
        Person(
            id = 4,
            name = context.getString(R.string.sample_person_gagarin_name),
            birthYear = 1934,
            deathYear = 1968,
            biography = context.getString(R.string.sample_person_gagarin_biography),
            portraitUrl = null,
            occupation = context.getString(R.string.sample_person_gagarin_occupation)
        ),
        Person(
            id = 5,
            name = context.getString(R.string.sample_person_kutuzov_name),
            birthYear = 1745,
            deathYear = 1813,
            biography = context.getString(R.string.sample_person_kutuzov_biography),
            portraitUrl = null,
            occupation = context.getString(R.string.sample_person_kutuzov_occupation)
        )
    )

    fun links(): List<EventPerson> = listOf(
        EventPerson(eventId = 1, personId = 1, role = EventPersonRole.INITIATOR),
        EventPerson(eventId = 2, personId = 2, role = EventPersonRole.INITIATOR),
        EventPerson(eventId = 3, personId = 3, role = EventPersonRole.INITIATOR),
        EventPerson(eventId = 4, personId = 4, role = EventPersonRole.PARTICIPANT),
        EventPerson(eventId = 5, personId = 5, role = EventPersonRole.INITIATOR)
    )
}
