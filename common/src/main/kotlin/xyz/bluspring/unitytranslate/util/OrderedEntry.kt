package xyz.bluspring.unitytranslate.util

@JvmRecord
data class OrderedEntry<T>(val value: T, val index: Int) : Comparable<OrderedEntry<T>> {
    override fun compareTo(other: OrderedEntry<T>): Int {
        return this.index.compareTo(other.index)
    }

    companion object {
        @JvmStatic
        fun <T> List<T>.toOrdered(): List<OrderedEntry<T>> {
            return this.mapIndexed { index, value -> OrderedEntry(value, index) }
        }
    }
}
