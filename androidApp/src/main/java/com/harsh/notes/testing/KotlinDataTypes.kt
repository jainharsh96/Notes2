package com.harsh.notes.testing

import java.util.LinkedList
import java.util.TreeSet
import kotlin.math.abs

class KotlinDataTypes {

    fun arrays(){
        // array constructor takes size and a lambda with passing index value to fill the array
        // arrays are always immutable in size, but the values can be changed
        val normalArray = Array(5) { it * 2 } // Creates an array of size 5 with values [0, 2, 4, 6, 8]
        normalArray.size  // array use .size

        val intArray = IntArray( 5){ it * 3 } // Creates an IntArray of size 5 with values [0, 3, 6, 9, 12]
        intArray.clone()
        val charArray = CharArray(5) { (it + 65).toChar() } // Creates a CharArray of size 5 with values ['A', 'B', 'C', 'D', 'E']
        charArray[1] = 'R'
        charArray[2] = 70.toChar() // change the value at index 2 to 'F'

        val stringArray = arrayOf("Hello", "World") // Creates an Array of Strings with values ["Hello", "World"]

        val preinit = arrayOf(1, 2, 3) // array with predefined values

        normalArray.sort() // sort the same array
        normalArray.sorted() // return a new sorted array, original array is unchanged

        abs(5-6)
        intArrayOf()
        for (i in charArray){

        }
        val stack = IntArray(4)
        val new = stack.filter { it > 0 }.toIntArray()
    }

    private fun strHashCode(str: String): String {
        var store = CharArray(26)
        for (ch in str){
            store[ch-'a']++
        }
        return String(store)
    }

    fun strings(){
        val charArray = CharArray(10)
        String(charArray)    // this is correct . charArray.toString() wrong , will give hashcode
        val str = "Hello, World!"
        str.substring(1)
        val charAtIndex5 = str[5] // get the character at index 5, which is ',' if not found return -1
        val substring = str.substring(0, 5) // get the substring from index 0 to 4, which is "Hello"
        val length = str.length // string use .lenght


        'f'.toInt() // get the ASCII value of the character 'f', which is 102
        'f'.code
        val value = 'f' - 'a' // get the difference between the ASCII values of 'f' and 'a', which is 5
        '5'.digitToInt() // get the integer value of the character '5', which is 5
        val has = str.filter { true }
        val indexOf = str.indexOf("World") // get the first char index of the substring "World", which is 7
        val upperCaseStr = str.uppercase() // convert the string to uppercase, which is "HELLO, WORLD!"
        val lowerCaseStr = str.lowercase() // convert the string to lowercase, which is "hello, world!"

        listOf<String>("a", "b", "c").joinToString(",") // join the list of strings into a single string, which is "a, b, c"
        val builder = StringBuilder()

        ",hello, cdvv, dvd,v ,".split(",", limit = 1) // split the string into a list of substrings based on the delimiter ",", which is ["", "hello, cdvv, dvd,v ,"]
        builder.append("Hello")
        builder.append(", ")
        builder
        val out = builder.toString() // convert the StringBuilder to String, which is "Hello, "
    }

    fun lists(){
        // lists are immutable by default, but you can create mutable lists
        val immutableList = listOf(1, 2, 3) // Creates an immutable list with values [1, 2, 3]
        val mutableList = mutableListOf(1, 2, 3) // Creates a mutable list with values [1, 2, 3]
        mutableList.add(0, 1)

        val set  = TreeSet<Int>()
        set.add(1)
        set.last()
      //  set.removeLast()

        immutableList.size  // list use .size
        mutableList.add(4) // add an element to the mutable list
        mutableList.removeAt(0) // remove the element at index 0

        val sortedList = immutableList.sorted() // returns a new sorted list, original list is unchanged
        mutableList.last()

        val stack  = ArrayDeque<Int>()

        val queue = ArrayDeque<Int>()

        queue.removeLastOrNull()
        val linkedList = LinkedList<Int>()
        linkedList
    }

    fun internalsOfKotlinLists(){
        // lists are implemented as classes in Kotlin, and they provide various functions to manipulate the list
        // for example, the List interface provides functions like size, get, indexOf, etc.
        // the MutableList interface provides additional functions like add, remove, clear, etc.
    }

    fun maps(){
        // maps are immutable by default, but you can create mutable maps
        val immutableMap = mapOf("a" to 1, "b" to 2, "c" to 3) // Creates an immutable map with key-value pairs
        val mutableMap = mutableMapOf("a" to 1, "b" to 2, "c" to 3) // Creates a mutable map with key-value pairs


        mutableMap
        immutableMap.size // map use .size
        val valueA = immutableMap["a"] // get the value associated with key "a", which is 1
        mutableMap["d"] = 4 // add a new key-value pair to the mutable map
        mutableMap.remove("b") // remove the key "b" and its associated value from the mutable map
        mutableMap.getOrDefault("e", 0) // get the value associated with key "e", if not found return 0

        val sortedMap = immutableMap.toSortedMap() // returns a new sorted map by keys, original map is unchanged
    }

    fun loops(){
        val list = listOf(1, 2, 3, 4, 5)

        // for loop
        for (item in list) {
            println(item)
        }

        // while loop
        var index = 0
        while (index < list.size) {
            println(list[index])
            index++
        }

        // do-while loop
        var count = 0
        do {
            println(count)
            count++
        } while (count < 5)

        repeat(5) { // repeat a block of code 5 times with 0 to 4 as the index
            println("This is repetition number $it") // 'it' is the current iteration index
        }

        list.forEachIndexed { index, i ->
            println("Element at index $index is $i") // 'index' is the current index, 'i' is the current element
        }

        for (i in 1..5) { // for loop with range from 1 to 5
            println(i)
        }

        for (i in 1 until 5) { // for loop with range from 1 to 4
            println(i)
        }

        for (i in 5 downTo 1) { // for loop with range from 5 down to 1
            println(i)
        }

        for (i in 1..10 step 2) { // for loop with range from 1 to 10 with a step of 2
            println(i)
        }

        for (i in list.indices){
            println("Element at index $i is ${list[i]}") // 'i' is the current index, 'list[i]' is the current element
        }

    }

    fun majorityElement(nums: IntArray): List<Int> {
        val counter = mutableMapOf<Int, Int>()
        val outPut = mutableListOf<Int>()
        for(num in nums.indices){
            val count = counter.getOrDefault(num, 0) + 1
            counter.put(num, count)
            if (count >= nums.size / 3){
                outPut.add(count)
                counter.put(num, -1)
            }
        }
        return outPut
    }



    var freqMap = mutableMapOf<Int, ArrayDeque<Int>>()
    val freqValueMap = mutableMapOf<Int, Int>()
    val set = TreeSet<Int>()

    fun push(`val`: Int) {
        val currentFreq = freqValueMap.getOrPut(`val`){ 0 }
        val nextFreqVals = freqMap.getOrPut(currentFreq + 1){ ArrayDeque<Int>() }
        nextFreqVals.add(`val`)
        set.add(currentFreq + 1)
    }

    fun pop(): Int {
        val topFreq = set.last()
        val topValues = freqMap[topFreq]!!
        val returnValue = topValues.removeLast()
        if(topValues.isEmpty()){
            freqMap.remove(topFreq)
        }
        return returnValue
    }
}