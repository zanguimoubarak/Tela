package cm.maroua.tela.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "clients")
data class TelaClientEntity(
    @PrimaryKey val id: Long,
    val initials: String,
    val fullName: String,
    val phone: String,
    val district: String,
    val orderCount: Int,
    val avatarColor: Long,
)

@Entity(
    tableName = "orders",
    foreignKeys = [
        ForeignKey(
            entity = TelaClientEntity::class,
            parentColumns = ["id"],
            childColumns = ["clientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("clientId")],
)
data class TelaOrderEntity(
    @PrimaryKey val id: Long,
    val clientId: Long,
    val commandNumber: String,
    val clothingType: String,
    val orderedAt: String,
    val deliveryAt: String,
    val status: String,
)

@Entity(
    tableName = "measurements",
    foreignKeys = [
        ForeignKey(
            entity = TelaOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("orderId")],
)
data class TelaMeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val position: Int,
    val label: String,
    val value: String,
)

@Entity(
    tableName = "progress_steps",
    foreignKeys = [
        ForeignKey(
            entity = TelaOrderEntity::class,
            parentColumns = ["id"],
            childColumns = ["orderId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("orderId")],
)
data class TelaProgressStepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val position: Int,
    val label: String,
    val isCompleted: Boolean,
)
