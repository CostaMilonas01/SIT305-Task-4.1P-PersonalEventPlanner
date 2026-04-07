package com.example.personaleventplanner.data

class EventRepository(private val eventDao: EventDao) {

    val allEvents = eventDao.getAllEvents()

    suspend fun insert(event: Event) {
        eventDao.insert(event)
    }

    suspend fun update(event: Event) {
        eventDao.update(event)
    }

    suspend fun delete(event: Event) {
        eventDao.delete(event)
    }

    suspend fun getEventById(id: Int): Event? {
        return eventDao.getEventById(id)
    }
}