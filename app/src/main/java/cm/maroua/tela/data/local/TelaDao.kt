package cm.maroua.tela.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TelaClientDao {
    @Query("SELECT * FROM clients ORDER BY fullName")
    fun observeClients(): Flow<List<TelaClientEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClients(clients: List<TelaClientEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClient(client: TelaClientEntity)

    @Update
    suspend fun updateClient(client: TelaClientEntity)

    @Delete
    suspend fun deleteClient(client: TelaClientEntity)

    @Query("SELECT COUNT(*) FROM clients")
    suspend fun countClients(): Int
}

@Dao
interface TelaOrderDao {
    @Query("SELECT * FROM orders ORDER BY id")
    fun observeOrders(): Flow<List<TelaOrderEntity>>

    @Query("SELECT * FROM orders WHERE clientId = :clientId ORDER BY id")
    fun observeOrdersForClient(clientId: Long): Flow<List<TelaOrderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrders(orders: List<TelaOrderEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: TelaOrderEntity)

    @Update
    suspend fun updateOrder(order: TelaOrderEntity)

    @Delete
    suspend fun deleteOrder(order: TelaOrderEntity)

    @Query("SELECT COUNT(*) FROM orders")
    suspend fun countOrders(): Int
}

@Dao
interface TelaMeasurementDao {
    @Query("SELECT * FROM measurements ORDER BY orderId, position")
    fun observeMeasurements(): Flow<List<TelaMeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE orderId = :orderId ORDER BY position")
    fun observeMeasurementsForOrder(orderId: Long): Flow<List<TelaMeasurementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurements(measurements: List<TelaMeasurementEntity>)

    @Query("DELETE FROM measurements WHERE orderId = :orderId")
    suspend fun deleteMeasurementsForOrder(orderId: Long)
}

@Dao
interface TelaProgressStepDao {
    @Query("SELECT * FROM progress_steps ORDER BY orderId, position")
    fun observeProgressSteps(): Flow<List<TelaProgressStepEntity>>

    @Query("SELECT * FROM progress_steps WHERE orderId = :orderId ORDER BY position")
    fun observeProgressStepsForOrder(orderId: Long): Flow<List<TelaProgressStepEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgressSteps(steps: List<TelaProgressStepEntity>)

    @Query("DELETE FROM progress_steps WHERE orderId = :orderId")
    suspend fun deleteProgressStepsForOrder(orderId: Long)
}
