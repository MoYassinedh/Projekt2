import com.google.gson.Gson
import com.google.gson.TypeAdapter
import com.google.gson.reflect.TypeToken
import com.google.gson.stream.JsonReader
import com.google.gson.stream.JsonWriter
import java.lang.reflect.Type
import java.util.concurrent.ArrayBlockingQueue

/**
 * Custom gson type Adapter for [ArrayBlockingQueue],
 * that stores not just the contents,
 * but also the capacity of the queue
 */
class ArrayBlockingQueueTypeAdapter<T>(
    private val elementType: Type
) : TypeAdapter<ArrayBlockingQueue<T>>() {
    private val gson = Gson()

    /**
     * Deserializes a json object for an ArrayBlockingQueue
     * by reading in its capacity and contents and then constructing an ArrayBlockingQueue from that
     * @param [JsonReader] reader from gson
     * @throws IllegalStateException if no capacity was stored for the queue
     * @return [ArrayBlockingQueue] read in queue
     */
    override fun read(reader: JsonReader): ArrayBlockingQueue<T> {
        val elementAdapter: TypeAdapter<T> =
            gson.getAdapter(TypeToken.get(elementType)) as TypeAdapter<T>

        var capacity: Int? = null
        val contents = mutableListOf<T>()

        reader.beginObject()
        while (reader.hasNext()) {
            when (reader.nextName()) {
                "capacity" -> capacity = reader.nextInt()
                "contents" -> {
                    reader.beginArray()
                    while (reader.hasNext()) {
                        contents.add(elementAdapter.read(reader))
                    }
                    reader.endArray()
                }
            }
        }
        reader.endObject()

        checkNotNull(capacity) {
            "No size for ArrayBlockingQueue was stored in json"
        }

        val queue = ArrayBlockingQueue<T>(capacity)
        queue.addAll(contents)
        return queue
    }

    /**
     * Serializes the queue as a json object consisting of its capacity
     * and its contents as a json array
     * @param [JsonWriter] writer from gson
     * @param [ArrayBlockingQueue] queue to serialize to json
     */
    override fun write(writer: JsonWriter, queue: ArrayBlockingQueue<T>) {
        val elementAdapter: TypeAdapter<T> =
            gson.getAdapter(TypeToken.get(elementType)) as TypeAdapter<T>

        writer.beginObject()
        writer.name("capacity")
        writer.value(queue.size + queue.remainingCapacity())

        writer.name("contents")
        writer.beginArray()
        for (elem in queue) {
            elementAdapter.write(writer, elem)
        }
        writer.endArray()

        writer.endObject()
    }
}
