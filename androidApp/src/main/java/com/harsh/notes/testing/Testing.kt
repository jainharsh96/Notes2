package com.harsh.notes.testing

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.collection.LruCache
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.async
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.channels.produce
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.cancel
import kotlinx.coroutines.flow.cancellable
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.job
import kotlinx.coroutines.joinAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.supervisorScope
import kotlinx.coroutines.withContext
import java.util.Collections
import java.util.LinkedList
import java.util.PriorityQueue
import java.util.Queue
import java.util.Stack
import java.util.TreeSet
import java.util.concurrent.Executor
import java.util.concurrent.Executors
import kotlin.coroutines.CoroutineContext
import kotlin.math.abs

class Solution {

    var freqMap = mutableMapOf<Int, ArrayDeque<Int>>()
    val freqValueMap = mutableMapOf<Int, Int>()
    val set = TreeSet<Int>()

    fun push(`val`: Int) {
        val currentFreq = freqValueMap.getOrPut(`val`){ 0 }
        val nextFreqVals = freqMap.getOrPut(currentFreq + 1){ ArrayDeque<Int>() }
        nextFreqVals.add(`val`)
        set.add(currentFreq + 1)
        freqValueMap[`val`] = currentFreq + 1
    }

    fun pop(): Int {
        val topFreq = set.last()
        val topValues = freqMap[topFreq]!!
        val returnValue = topValues.removeLast()
        if(topValues.isEmpty()){
            freqMap.remove(topFreq)
            set.remove(topFreq)
        }
        freqValueMap[returnValue] = topFreq - 1
        return returnValue
    }

    fun asteroidCollision(asteroids: IntArray): IntArray {
        if(asteroids.size == 0) return intArrayOf()

        val stack = IntArray(asteroids.size)
        var stackI = -1

        var index = 1

        while(index < asteroids.size){
            val asteroid = asteroids[index]
            val isAsteroidRight = asteroid > 0

            if(stackI < 0){
                stack[++stackI] = asteroid
                index++
                continue
            }
            val stackL = stack[stackI]
            val isStackLRight = stackL > 0

            if((asteroid + stackL) == 0){
                stack[stackI--] = 0
                index++
            } else if (isStackLRight == isAsteroidRight) {
                stack[++stackI] = asteroid
                index++
            } else if (abs(asteroid) > abs(stackL)){
                stack[stackI--] = 0
            } else {
                index++
            }
        }

        return stack.filter{ it != 0 }.toIntArray()
    }


    fun removeNthFromEnd(head: ListNode?, n: Int): ListNode? {
        val dummyNode = ListNode(0)
        dummyNode.next = head
        var firstPointer: ListNode? = dummyNode
        var lastMinusNPointer: ListNode? = dummyNode

        var pointerRan = 0

        while (firstPointer != null && pointerRan <= n) {
            firstPointer = firstPointer.next
            pointerRan++
        }

        while (firstPointer != null) {
            firstPointer = firstPointer.next
            lastMinusNPointer = lastMinusNPointer?.next
        }
        // remove node
        lastMinusNPointer?.next = lastMinusNPointer.next?.next
        return dummyNode.next
    }

    fun reverseKGroup(head: ListNode?, k: Int): ListNode? {
        val dummyNode = ListNode(0)
        dummyNode.next = head

        var headPrev : ListNode? = dummyNode
        while (headPrev != null){
            headPrev = swapNotes(headPrev, k)
        }
        return dummyNode.next
    }

    /*
    return head prev and revert swap if remain nodes is less than k
     */
    fun swapNotes(headPrev: ListNode, k: Int): ListNode? {
        val tree = LinkedList<Int>()
        tree.addFirst(1)
        tree.addLast(3)
        tree.removeFirst()
        tree.removeFirst()
        val array = arrayOf<Int>()
        array.size
        val isin = 5 in IntRange(1,10)
        val arrayList = arrayListOf<Int>()
        arrayList.size
        arrayList.filter { it > 5 }.forEach {

        }
        val mutablelist = mutableListOf<Int>()
        mutablelist.add(1)
        val set = LinkedHashSet<Int>()
        set.add(1)
        arrayList.sort()

        val array2 = IntArray(10){-1}
        for (index in 1 until 10){

        }
        return headPrev
    }

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun nextGreaterLeft(arr: IntArray): IntArray {
        val pq = PriorityQueue<String>({ a, b -> a.compareTo(b) })
        val n = arr.size
        val result = IntArray(n) { -1 }
        val stack = mutableListOf<Int>() // store indices

        for (i in arr.indices) {
            // If current is greater than stack top element → next greater found
            while (stack.isNotEmpty() && arr[i] > arr[stack.last()]) {
                val idx = stack.removeLast()
                result[idx] = arr[i]
            }
            stack.addLast(i)
        }
        return result
    }

    val directions = listOf(intArrayOf(1,0),intArrayOf(-1,0),intArrayOf(0,1),intArrayOf(0, -1))
    fun exist(board: Array<CharArray>, word: String): Boolean {
        for (rowI in board.indices){
            for (columnI in board[rowI].indices){
                if (board[rowI][columnI] == word[0] && find(board, word.toCharArray(), rowI, columnI, 0)){
                    return true
                }
            }
        }
        return false
    }

    fun find(board: Array<CharArray>, word: CharArray, rowI : Int, columnI : Int, wordI : Int) : Boolean{
        if (wordI == word.size) return true
        if (rowI < 0 || columnI < 0 || rowI >= board.size || columnI >= board[0].size || board[rowI][columnI] == '@') return false
        if (board[rowI][columnI] != word[wordI]) return false
        val wordCache = board[rowI][columnI]
        board[rowI][columnI] = '@'
        for (direction in directions){
            if (find(board, word, rowI + direction[0], columnI + direction[1], wordI+1)){
                return true
            }
        }
        board[rowI][columnI] = wordCache
        return false
    }

    lateinit var dp : Array<IntArray>
    fun maxProfit(prices: IntArray, fee: Int): Int {
        dp = Array(prices.size){ IntArray(2){-1} }
        return getProfit(prices, fee, 0, true)
    }

    fun getProfit(prices: IntArray, fee: Int, startI : Int, buy : Boolean) : Int {
        if (startI >= prices.size) return 0

        if (dp[startI][if (buy) 1 else 0] != -1) return dp[startI][if (buy) 1 else 0]
        var maxProfit = 0
        if (buy){
            val doBuy = -prices[startI] + getProfit(prices, fee, startI + 1, false)
            val skipBuy = getProfit(prices, fee, startI + 1, true)
            maxProfit = Math.max(doBuy, skipBuy)
        } else {
            val doSell = prices[startI] - fee + getProfit(prices, fee, startI + 1, true)
            val skipSell = getProfit(prices, fee, startI + 1, false)
            maxProfit = Math.max(doSell, skipSell)
        }
        dp[startI][if (buy) 1 else 0] = Math.max(0, maxProfit)
        return Math.max(0, maxProfit)
    }

                                                        // 3,1,-2,-5,2,-4
    fun rearrangeArray(nums: IntArray): IntArray {
        var evenPointer = 0
        var oddPointer = 1
        var numsIndex = 0
        while (numsIndex < nums.size){
            val temp = nums[numsIndex]
            if (nums[numsIndex] > 0){
                if (numsIndex % 2 == 0){
                    numsIndex++
                    if (evenPointer + 2 < nums.size){
                        evenPointer += 2
                    }
                    continue
                }
                nums[numsIndex] = nums[evenPointer]
                nums[evenPointer] = temp
                if (numsIndex == evenPointer){
                    numsIndex++
                }
                if (evenPointer + 2 < nums.size){
                    evenPointer += 2
                }
            } else {
                if (numsIndex % 2 == 1){
                    numsIndex++
                    if (oddPointer + 2 < nums.size){
                        oddPointer += 2
                    }
                    continue
                }
                nums[numsIndex] = nums[oddPointer]
                nums[oddPointer] = temp
                if (numsIndex == oddPointer){
                    numsIndex++
                }
                if (oddPointer + 2 < nums.size){
                    oddPointer += 2
                }
            }
        }
        return nums
    }

    fun search1(nums: IntArray, target: Int): Int {
        var leftI = 0
        var rightI = nums.size - 1
        while (leftI <= rightI){
            val mid =  leftI + (rightI - leftI) / 2
            if (nums[mid] == target){
                return mid
            } else if (target > nums[mid]){
                leftI = mid + 1

            } else {
                rightI = mid - 1
            }
        }
        return -1
    }

    fun searchInsert(nums: IntArray, target: Int): Int {
        var leftI = 0
        var rightE = nums.size
        while (leftI < rightE){
            val mid = leftI + (rightE - leftI) / 2
            if (target > nums[mid]){
                leftI = mid + 1
            } else {
                rightE = mid
            }
        }
        return leftI
    }

    fun search(nums: IntArray, target: Int): Boolean {
        var leftI = 0
        var rightI = nums.size -1
        while (leftI <= rightI){
            val mid = leftI + (rightI - leftI) / 2
            if (nums[mid] == target) return true
            if (nums[leftI] == nums[mid] && nums[mid] == nums[rightI]) {
                leftI++
                rightI--
                continue
            }
            if (nums[leftI] <= nums[mid]){
                if (target <= nums[mid] && target >= nums[leftI]){
                    rightI = mid - 1
                } else {
                    leftI = mid + 1
                }
            } else {
                if (target >= nums[mid] && target <= nums[rightI]){
                    leftI = mid + 1
                } else {
                    rightI = mid - 1
                }
            }
        }
        val map = linkedMapOf<Int, Int>()
        map.keys.toList()
        return false
    }

    fun topKFrequent(nums: IntArray, k: Int): IntArray {
        val pq = PriorityQueue<Map.Entry<Int, Int>>(){a, b -> b.value - a.value }
        val map = mutableMapOf<Int, Int>()
        nums.forEach {
            map[it] = map.getOrDefault(it, 0) + 1
        }
        map.entries.forEach {
            pq.add(it)
            if(pq.size > k){
                pq.poll()
            }
        }
        val output = IntArray(k)

        var index = 0
        val out = pq.map { it.key }.toIntArray()
        while(pq.isEmpty().not()){
            output[index++] = pq.poll().key
        }
        return output
    }

    fun coinChange(coins: IntArray, amount: Int): Int {
        return getCount(coins, 0, amount) ?: -1
    }

    // return number of coints count
    fun getCount(coins : IntArray, startI : Int, remainAmt : Int) : Int? {
        if(startI >= coins.size || remainAmt < 0) {
            return null
        } else if (remainAmt == 0) {
            return 0
        }

        val notPick = getCount(coins, startI + 1, remainAmt) ?: 0
        val pick = 1 + (getCount(coins, startI + 1, remainAmt - coins[startI]) ?: -1)
        val pickAgain = 1 + (getCount(coins, startI, remainAmt - coins[startI]) ?: -1)
        return minOf(minOf(notPick, pick), pickAgain)
    }

    fun leastInterval(tasks: CharArray, n: Int): Int {
        val feqS = linkedMapOf<Char, Int>()
        val lSet = LinkedHashSet<Int>()
        val queue : Queue<Int> = LinkedList<Int>()
        queue.peek()
        val range = IntRange(1, 5)
        lSet.add(1)
        val treeset = TreeSet<Int>()

        var intervals = 0
        tasks.forEach{ char ->
            feqS[char] = feqS.getOrDefault(char, 0) + 1
        }
        while(feqS.isEmpty().not()){
            val uTask = feqS.keys.toList().sortedDescending()
            var loop = -1
            while(loop++ < n){
                intervals++
                val char = uTask.getOrNull(loop) ?: continue
                if(feqS[char] == 1){
                    feqS.remove(char)
                } else {
                    feqS[char] = feqS[char]!! - 1
                }
            }
        }
        return intervals
    }

    fun leastInterval1(tasks: CharArray, n: Int): Int {
        if (tasks.isEmpty()) return 0

        // Step 1: count frequencies
        val freq = IntArray(26)
        for (c in tasks) {
            freq[c - 'A']++
        }

        // Step 2: find max frequency
        val maxFreq = freq.maxOrNull()!!

        // Step 3: count how many tasks have that max frequency
        val numMax = freq.count { it == maxFreq }

        // Step 4: compute the formula for bottleneck
        val partCount = maxFreq - 1
        val partLength = n + 1
        val intervalsByFormula = partCount * partLength + numMax

        // Step 5: result is max between total tasks and formula
        return maxOf(tasks.size, intervalsByFormula)
    }

    fun removeKdigits(num: String, k: Int): String {
        var smallNum = "-"
        for(index in 0 .. num.length - k){
            smallNum = getSmallNumber(num, smallNum, index, index + k)
        }
        return if(smallNum == "-") "0" else smallNum
    }

    // handle empty comparing also
    // smallNum is valid string. and num might be invalid
    fun getSmallNumber(num : String, comparing : String, numStartI : Int, numEndE : Int) : String {
        var firstNum = num.removeRange(numStartI, numEndE)
        var isFirstZero = true
        var nonZeroIndex = 0
        for(index in 0 until firstNum.length){
            isFirstZero = firstNum[index] == '0' && isFirstZero
            nonZeroIndex = index
            if(isFirstZero.not()) {
                break
            }
        }
        firstNum = firstNum.substring(nonZeroIndex, firstNum.length)
        if(comparing == "-") return firstNum

        if(firstNum.length > comparing.length){
            return comparing
        } else if(comparing.length > firstNum.length){
            return firstNum
        } else {
            var i = 0
            while(i < comparing.length){
                if(firstNum[i] == comparing[i]){
                    i++
                } else if(firstNum[i] > comparing[i]){
                    return comparing
                } else {
                    return firstNum
                }
            }
        }
        return comparing
    }
}

class ListNode(var `val`: Int) {
    var next: ListNode? = null

    override fun toString(): String {
        return `val`.toString()
    }

    fun rotateString(s: String, goal: String): Boolean {
        if (s == goal) return true
        for (sCharI in 1 until s.length){
            val preStr = s.substring(0, sCharI)
            val postStr = s.substring(sCharI, s.length)
            if (postStr + preStr == goal) return true
        }
        return false
    }

    fun getConcatenation(nums: IntArray): IntArray {
        val length = nums.size
        val test = Array<Int>(5){-1}.toIntArray()
        val out = IntArray(length*2){0}
        repeat(length){ index ->
            out[index] = nums[index]
            out[index + length] = nums[index]
        }
        return out
    }

    fun frequencySort(s: String): String {
        val freqMap = mutableMapOf<Char, Int>()
        val pq = PriorityQueue<Map.Entry<Char, Int>>({ a, b -> b.value - a.value})
        s.forEach {
            freqMap[it] = freqMap.getOrDefault(it, 0) + 1
        }
        freqMap.entries.forEach {
            pq.add(it)
        }
        val output = StringBuilder()
        while (pq.isNotEmpty()){
            val entity = pq.poll() ?: break
            output.append(CharArray(entity.value){ entity.key })
        }
        return output.toString()
    }

    fun maxDepth(s: String): Int {
        var maxDepth = 0
        var currentDepth = 0
        s.forEach {
            when(it){
                '(' -> {
                    currentDepth++
                    maxDepth = Math.max(maxDepth, currentDepth)
                }
                ')' -> {
                    currentDepth--
                }
            }
        }
        return maxDepth
    }

    fun romanToInt(s: String): Int {
        val romanMap = mapOf('I' to 1, 'V' to 5, 'X' to 10, 'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000)
        var output = 0
        for (i in 0 until s.length - 1){
            output += romanMap[s[i]] ?: 0

        }
        return output
    }

    fun middleNode(head: ListNode?): ListNode? {
        var firstP : ListNode? = head
        var secondP : ListNode? = head
        while (firstP != null && firstP.next != null){
            firstP = firstP.next?.next
            secondP = secondP?.next
        }
        return secondP
    }

    fun myPow(x: Double, n: Int): Double {
        var pow = Math.abs(n)
        var output = 1.0
        while (pow-- > 0){
            output *= x*pow
        }
        return if (n >= 0) output else 1 / output
    }

    val globalOutput by lazy { mutableSetOf<List<Int>>() }
    fun combinationSum2(candidates: IntArray, target: Int): List<List<Int>> {
        makeCombination(candidates, target, 0, mutableListOf())
        return globalOutput.toList()
    }

    fun makeCombination(candidates: IntArray, target: Int, startI: Int, tempOut : MutableList<Int>){
        if (target == 0){
            globalOutput.add(tempOut.sorted())
            return
        } else if (target < 0) return
        else if (startI >= candidates.size) return

        makeCombination(candidates, target, startI + 1, tempOut)
        tempOut.add(candidates[startI])
        makeCombination(candidates, target - candidates[startI], startI + 1, tempOut)
      //  tempOut.removeLast()
    }
}

class MyStack() {

    val queue1 : Queue<Int> = LinkedList()
    val queue2 : Stack<Int> = Stack()

    fun push(x: Int) {
        queue1
        if (queue1.isNotEmpty()){
            queue1.offer(x)
        } else {
            queue2.add(x)
        }
    }
}

class MinStack() {

    val stack  = Stack<Int>()
    val set = TreeSet<Int>()

    fun push(`val`: Int) {
        stack.push(`val`)
        set.add(`val`)
    }

    fun pop() {
        set.remove(stack.pop())
    }

    fun top(): Int {
        return stack.peek()
    }

    fun getMin(): Int {
        return if (set.isEmpty()) 0 else set.first()
    }
}

suspend fun testingSuspend() {
    coroutineScope {

    }
}

suspend fun testingChannel(){
    val channel = Channel<Int>()
    channel.send(1)

    channel.receive()
    for (item in channel){

    }
}

fun doSomething(value : Int) = flow { emit("") }

suspend fun testingFlows() {
    val flowOf = flowOf(1,2,3,4)
    val newFlow = flowOf.flatMapLatest { doSomething(it) }
    val flow = flow {
        emit(1)
    }
    flow.toList()
    flow.onEach {

    }.launchIn(CoroutineScope(Dispatchers.Default))
    flow.collect { value ->
    }
    flow.first()

    val hotFlow = flow {
        emit(1)
    }.stateIn(CoroutineScope(Dispatchers.Default))

    val channelFlow = channelFlow {
        send(12)
        close()
        launch { send(1) }
        launch { send(1) }
        // after this line does flow cancel automatic or not ?
    }.buffer(capacity = 1000, onBufferOverflow = BufferOverflow.DROP_OLDEST)

    channelFlow.collect {
        
    }
    val stateflow = MutableStateFlow(1)
    val sharedFlow = MutableSharedFlow<Int>()

    stateflow.update { 123 }
}


fun dosomething(){
    val car = Car.Builder().apply {
        brand = ""
    }.build()

    val car2 = with(Car.Builder()){
        brand = ""
        build()
    }
    var car3 : Car = Car.SafeBuilder().apply {
        brand = ""
    }.buildSafe()

    val cache = LruCache<String, Int>(5)
    cache.put("to", 3)
    cache.get("2")

    val job = runBlocking {
        delay(1000)
    }
    val myScope = CoroutineScope(Dispatchers.Default + Job())
    val job1 = myScope.launch {
        delay(1000)

    }
    Executors.newCachedThreadPool().asCoroutineDispatcher()
    myScope.launch {
        val job = launch {

        }
        job.cancel()
        launch(start = CoroutineStart.LAZY) {
            delay(1000)
        }
        async {

        }.start()
        withContext(Job()){

        }
        runBlocking {

        }
        supervisorScope {

        }
        val output = coroutineScope {
            delay(1000)
            "hahs"
        }
    }
    myScope.isActive
    job1.isActive
}

class Car private constructor(
    val brand: String,
    val engine: Engine,
    val wheels: List<Wheel>
) {
    class Builder {
        var brand: String = ""
        private val wheels = mutableListOf<Wheel>()
        lateinit var engine: Engine

        fun engine(block: Engine.() -> Unit) {
            engine = Engine().apply(block)
        }

        fun wheel(block: Wheel.() -> Unit) {
            wheels.add(Wheel().apply(block))
        }

        fun build(): Car = Car(brand, engine, wheels)
    }

    class SafeBuilder {
        private val lock = Any()
        var brand: String = ""
        private val wheels = mutableListOf<Wheel>()
        lateinit var engine: Engine

        fun engine(block: Engine.() -> Unit) {
            engine = Engine().apply(block)
        }

        fun wheel(block: Wheel.() -> Unit) {
            wheels.add(Wheel().apply(block))
        }

        fun buildSafe(): Car {
            return synchronized(lock) {
                Car(brand, engine, wheels)
            }
        }
    }
}

open class NormalClass(val nUseriD : String)

data class DataUser(val useriD : String) : NormalClass("")


class Engine {
    var type: String = ""
    var horsepower: Int = 0
}

class Wheel {
    var size: Int = 0
}