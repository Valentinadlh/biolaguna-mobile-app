package com.biolagoon.monitor.data.di

import com.biolagoon.monitor.data.repository.BuoyRepository
import com.biolagoon.monitor.data.repository.ChatRepository
import com.biolagoon.monitor.data.repository.FakeBuoyRepository
import com.biolagoon.monitor.data.repository.FakeChatRepository
import com.biolagoon.monitor.data.repository.SupabaseBuoyRepository
import com.biolagoon.monitor.data.repository.VercelChatRepository

object ServiceLocator {
    val buoyRepository: BuoyRepository by lazy { SupabaseBuoyRepository() }
    val chatRepository:
            ChatRepository by lazy {
        VercelChatRepository()
    }
}
