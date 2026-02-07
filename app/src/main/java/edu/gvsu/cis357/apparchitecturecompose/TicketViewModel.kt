package edu.gvsu.cis357.apparchitecturecompose

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class TicketType { Regular, Student, Child, VIP}

data class Ticket(val category: TicketType = TicketType.Regular, val available: Int)

class TicketViewModel: ViewModel() {
//    private val _availableTickets = MutableStateFlow(10)
//    val availableTickets = _availableTickets.asStateFlow()
//
//    private val _regularTickets = MutableStateFlow(Ticket(TicketType.Regular, 20))
//    private val _studentTickets = MutableStateFlow(Ticket(TicketType.Student, 10))
//
//    val regularTix = _regularTickets.asStateFlow().map { it.available }
//    val studentTix = _studentTickets.asStateFlow().map { it.available }
    private val ticketInventory = mutableMapOf(
        TicketType.Regular to 20, TicketType.Student to 10,TicketType.Child to 30, TicketType.VIP to 5 )
    val ticketCategories = flowOf(ticketInventory.keys.toList())
    private val _currentTixCategory = MutableStateFlow(TicketType.Regular)
    val currentTicketCategory = _currentTixCategory.asStateFlow()
    private val _availableTickets =
        MutableStateFlow(ticketInventory[TicketType.Regular] ?: 0)
    val availableTickets = _availableTickets.asStateFlow()
    fun updateTicketCategory(t: TicketType) {
        _currentTixCategory.value = t
        _availableTickets.value = ticketInventory[t] ?: 0
    }


    fun purchaseTickets(tixCount: Int) {
        if (tixCount <= _availableTickets.value)
            _availableTickets.value -= tixCount

    }

    fun purchaseTicketByType (t: TicketType, tixCount: Int) {


        val currentCount = ticketInventory[t] ?: return

        // Prevent negative inventory and invalid purchases
        if (tixCount <= 0 || tixCount > currentCount) return

        ticketInventory.computeIfPresent(t) { _, count ->
            count - tixCount
        }

        // Update available tickets so UI refreshes
        _availableTickets.value = ticketInventory[t] ?: 0
    }
}