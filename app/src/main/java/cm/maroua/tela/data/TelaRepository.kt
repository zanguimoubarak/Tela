package cm.maroua.tela.data

import android.content.Context
import cm.maroua.tela.data.local.TelaClientEntity
import cm.maroua.tela.data.local.TelaDatabase
import cm.maroua.tela.data.local.TelaMeasurementEntity
import cm.maroua.tela.data.local.TelaOrderEntity
import cm.maroua.tela.data.local.TelaProgressStepEntity
import cm.maroua.tela.data.local.toEntity
import cm.maroua.tela.data.local.toMeasurementEntities
import cm.maroua.tela.data.local.toModel
import cm.maroua.tela.data.local.toProgressStepEntities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class TelaRepository private constructor(
    private val database: TelaDatabase,
) {
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val clientDao = database.clientDao()
    private val orderDao = database.orderDao()
    private val measurementDao = database.measurementDao()
    private val progressStepDao = database.progressStepDao()

    val clients: Flow<List<TelaClient>> = clientDao.observeClients()
        .combine(orderDao.observeOrders()) { clients, orders ->
            val orderCounts = orders.groupingBy { it.clientId }.eachCount()
            clients.map { client ->
                client.copy(orderCount = orderCounts[client.id] ?: client.orderCount).toModel()
            }
        }

    val orders: Flow<List<TelaOrder>> = combine(
        orderDao.observeOrders(),
        clientDao.observeClients(),
        measurementDao.observeMeasurements(),
        progressStepDao.observeProgressSteps(),
    ) { orders, clients, measurements, progressSteps ->
        val clientsById = clients.associateBy { it.id }
        val measurementsByOrder = measurements.groupBy { it.orderId }
        val progressByOrder = progressSteps.groupBy { it.orderId }

        orders.map { order ->
            order.toModel(
                client = clientsById[order.clientId],
                measurements = measurementsByOrder[order.id].orEmpty(),
                progress = progressByOrder[order.id].orEmpty(),
            )
        }
    }

    val profile: Flow<TelaWorkshopProfile> = TelaDemoRepository.profile.asFlowState()

    val dashboardStats: Flow<TelaDashboardStats> = combine(clients, orders) { clients, orders ->
        TelaDemoRepository.dashboardStats.copy(
            monthlyOrders = TelaDemoRepository.dashboardStats.monthlyOrders.coerceAtLeast(orders.size),
            totalClients = clients.size + 43,
        )
    }

    val featuredOrder: Flow<TelaOrder> = orders
        .combine(TelaDemoRepository.featuredOrder.asFlowState()) { orders, fallback -> orders.firstOrNull() ?: fallback }

    init {
        repositoryScope.launch { prepopulateIfEmpty() }
    }

    suspend fun insertClient(client: TelaClient) = clientDao.insertClient(client.toEntity())

    suspend fun updateClient(client: TelaClient) = clientDao.updateClient(client.toEntity())

    suspend fun deleteClient(client: TelaClient) = clientDao.deleteClient(client.toEntity())

    fun ordersForClient(clientId: Long): Flow<List<TelaOrder>> = combine(
        orderDao.observeOrdersForClient(clientId),
        clientDao.observeClients(),
        measurementDao.observeMeasurements(),
        progressStepDao.observeProgressSteps(),
    ) { orders, clients, measurements, progressSteps ->
        val clientsById = clients.associateBy { it.id }
        val measurementsByOrder = measurements.groupBy { it.orderId }
        val progressByOrder = progressSteps.groupBy { it.orderId }

        orders.map { order ->
            order.toModel(
                client = clientsById[order.clientId],
                measurements = measurementsByOrder[order.id].orEmpty(),
                progress = progressByOrder[order.id].orEmpty(),
            )
        }
    }

    private suspend fun prepopulateIfEmpty() = withContext(Dispatchers.IO) {
        if (clientDao.countClients() > 0 || orderDao.countOrders() > 0) return@withContext

        val demoClients = TelaDemoRepository.clients
        val clientEntities = demoClients.map { it.toEntity() }
        val clientIdsByName = demoClients.associate { it.fullName to it.id }
        val clientIdsByInitials = demoClients.associate { it.initials to it.id }
        val orderEntities = mutableListOf<TelaOrderEntity>()
        val measurementEntities = mutableListOf<TelaMeasurementEntity>()
        val progressEntities = mutableListOf<TelaProgressStepEntity>()

        TelaDemoRepository.orders.forEach { order ->
            val clientId = clientIdsByName[order.clientName]
                ?: clientIdsByInitials[order.clientInitials]
                ?: demoClients.first().id
            orderEntities += order.toEntity(clientId)
            measurementEntities += order.toMeasurementEntities()
            progressEntities += order.toProgressStepEntities()
        }

        clientDao.insertClients(clientEntities)
        orderDao.insertOrders(orderEntities)
        measurementDao.insertMeasurements(measurementEntities)
        progressStepDao.insertProgressSteps(progressEntities)
    }

    companion object {
        val initialClients: List<TelaClient> = TelaDemoRepository.clients
        val initialOrders: List<TelaOrder> = TelaDemoRepository.orders
        val initialDashboardStats: TelaDashboardStats = TelaDemoRepository.dashboardStats
        val initialProfile: TelaWorkshopProfile = TelaDemoRepository.profile
        val initialFeaturedOrder: TelaOrder = TelaDemoRepository.featuredOrder

        @Volatile
        private var instance: TelaRepository? = null

        fun getInstance(context: Context): TelaRepository = instance ?: synchronized(this) {
            instance ?: TelaRepository(TelaDatabase.getInstance(context)).also { instance = it }
        }
    }
}

private fun <T> T.asFlowState(): Flow<T> = flowOf(this)
