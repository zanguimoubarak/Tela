package cm.maroua.tela.data.local

import cm.maroua.tela.data.TelaClient
import cm.maroua.tela.data.TelaMeasurement
import cm.maroua.tela.data.TelaOrder
import cm.maroua.tela.data.TelaOrderStatus
import cm.maroua.tela.data.TelaProgressStep

fun TelaClientEntity.toModel(): TelaClient = TelaClient(
    id = id,
    initials = initials,
    fullName = fullName,
    phone = phone,
    district = district,
    orderCount = orderCount,
    avatarColor = avatarColor,
)

fun TelaClient.toEntity(): TelaClientEntity = TelaClientEntity(
    id = id,
    initials = initials,
    fullName = fullName,
    phone = phone,
    district = district,
    orderCount = orderCount,
    avatarColor = avatarColor,
)

fun TelaOrder.toEntity(clientId: Long): TelaOrderEntity = TelaOrderEntity(
    id = id,
    clientId = clientId,
    commandNumber = commandNumber,
    clothingType = clothingType,
    orderedAt = orderedAt,
    deliveryAt = deliveryAt,
    status = status.name,
)

fun TelaOrder.toMeasurementEntities(): List<TelaMeasurementEntity> = measurements.mapIndexed { index, measurement ->
    TelaMeasurementEntity(
        orderId = id,
        position = index,
        label = measurement.label,
        value = measurement.value,
    )
}

fun TelaOrder.toProgressStepEntities(): List<TelaProgressStepEntity> = progress.mapIndexed { index, step ->
    TelaProgressStepEntity(
        orderId = id,
        position = index,
        label = step.label,
        isCompleted = step.isCompleted,
    )
}

fun TelaMeasurementEntity.toModel(): TelaMeasurement = TelaMeasurement(label = label, value = value)

fun TelaProgressStepEntity.toModel(): TelaProgressStep = TelaProgressStep(label = label, isCompleted = isCompleted)

fun TelaOrderEntity.toModel(
    client: TelaClientEntity?,
    measurements: List<TelaMeasurementEntity>,
    progress: List<TelaProgressStepEntity>,
): TelaOrder = TelaOrder(
    id = id,
    commandNumber = commandNumber,
    clientInitials = client?.initials.orEmpty(),
    clientName = client?.fullName.orEmpty(),
    clothingType = clothingType,
    orderedAt = orderedAt,
    deliveryAt = deliveryAt,
    status = TelaOrderStatus.entries.firstOrNull { it.name == status } ?: TelaOrderStatus.Pending,
    measurements = measurements.sortedBy { it.position }.map { it.toModel() },
    progress = progress.sortedBy { it.position }.map { it.toModel() },
)
