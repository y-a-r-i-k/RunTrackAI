package com.runtrack.routes

import com.runtrack.diary.GatewayResult
import com.runtrack.domain.route.RoutePlanner

/** Порт к серверу для раздела «Маршруты». Для клиента сервер это ещё одна реализация RoutePlanner. */
interface RouteGateway : RoutePlanner {
    /** Настроены ли маршруты на сервере. */
    suspend fun checkAvailable(): GatewayResult<Unit>
}
