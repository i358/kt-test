import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withContext
import org.junit.jupiter.api.Test
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds
import kotlin.time.measureTime

class CoroutineTest {

    @Test
    fun `main thread`() = runBlocking<Unit> {
        val elapsed = measureTime {
            val balance = async { getBalance() }
            val user = async { getUser() }
            println("${user.await()}: ${balance.await()}")
        }
        println(elapsed)
    }

    @Test
    fun `launch test`() = runBlocking<Unit> {
        val job = launch {
          try {
              delay(3.seconds)
              println("Job completed")
          } finally {
              println("Cleaning up")
          }
        }

        delay(1.seconds)
        job.cancelAndJoin()
        println("End of the scope")
    }

    @Test
    fun `thread test`() = runBlocking<Unit> {
        println(Thread.currentThread().name)

        withContext(Dispatchers.IO){
            println(Thread.currentThread().name)
        }

        println(Thread.currentThread().name)
    }

    suspend fun getUser(): String {
        delay(1.seconds)
        return "Walter"
    }

    suspend fun getBalance(): Int {
        delay(2.seconds)
        return 100
    }

}