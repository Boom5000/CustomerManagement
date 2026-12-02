package com.example.customermanagement

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize DBHelper
        val dbHelper = DBHelper(this, null)

        setContent {
            SQLiteScreen(dbHelper)
        }
    }


    @Composable
    fun SQLiteScreen(dbHelper: DBHelper) {

        fun RecordReset(){
            val ResetTable = arrayOf(arrayOf("111111", "Zac", "Zacmail", "00011232"),
                arrayOf("222222", "Gem", "Shine", "00213456"),
                arrayOf("333333", "Theo", "Gmail", "01126712"),
                arrayOf("444444", "Sol", "Solar", "99999999"),
                arrayOf("555555", "Jar", "King", "165701")
            )
            for (customer in ResetTable){
                val intID = customer[0].toInt()
                dbHelper.addCustomer(intID,customer[1],customer[2],customer[3])
            }
        }
        // State variables for UI inputs and data list
        var customerIDString by remember { mutableStateOf("") }
        var customerID by remember { mutableIntStateOf(0) }
        var customerName by remember { mutableStateOf("") }
        var customerEmail by remember { mutableStateOf("") }
        var customerMobile by remember { mutableStateOf("") }
        var customerList by remember { mutableStateOf(listOf<customer>()) }
        val context = LocalContext.current
        RecordReset()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // User Input Fields
            OutlinedTextField(
                value = customerIDString,
                onValueChange = { input ->
                    // Filter to ensure only digits are accepted (or allow decimals)
                    if (input.all { it.isDigit() }) {
                        customerIDString = input
                    }
                },
                label = { Text("Customer ID") }
            )
            OutlinedTextField(
                value = customerName,
                onValueChange = { customerName = it },
                label = { Text("Customer Name") }
            )
            OutlinedTextField(
                value = customerEmail,
                onValueChange = { customerEmail = it },
                label = { Text("Customer Email") }
            )
            OutlinedTextField(
                value = customerMobile,
                onValueChange = { customerMobile = it },
                label = { Text("Customer Mobile") }
            )

            Spacer(modifier = Modifier.height(16.dp))
            // ADD Customer Button
            Button(
                onClick = {
                    if (customerIDString.isNotEmpty() && customerName.isNotEmpty() && customerEmail.isNotEmpty() && customerMobile.isNotEmpty()) {
                        customerID = customerIDString.toInt()
                        dbHelper.addCustomer(customerID, customerName, customerEmail, customerMobile)
                        Toast.makeText(
                            context,
                            "$customerName added to database",
                            Toast.LENGTH_SHORT
                        ).show()
                        customerID = 0; customerIDString = ""; customerName = ""; customerEmail = ""; customerMobile = ""
                    } else {
                        Toast.makeText(context, "Please Fill in Missing Values", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("ADD Customer")
            }
            // DELETE Customer BY Name Button
            Button(
                onClick = {
                    if (customerIDString.isNotEmpty()) {
                        customerID = customerIDString.toInt()
                        val rows = dbHelper.deleteCustomer(customerID)
                        val message = when (rows) {
                            0 -> "Nothing deleted"
                            else -> "$rows customer deleted"
                        }
                        Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    } else{
                        Toast.makeText(context, "Please insert ID", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("DELETE Customer BY ID")
            }
            // UPDATE Customer BY Name Button
            Button(
                onClick = {
                    if (customerIDString.isNotEmpty() && customerName.isNotEmpty() && customerEmail.isNotEmpty() && customerMobile.isNotEmpty()) {
                        customerID = customerIDString.toInt()
                        val rows = dbHelper.updateCustomer(
                            customerID,
                            customerName,
                            customerEmail,
                            customerMobile
                        )
                        Toast.makeText(context, "$rows customers updated", Toast.LENGTH_LONG).show()
                    } else if(customerIDString.isEmpty()){
                        Toast.makeText(context, "Please insert ID", Toast.LENGTH_LONG).show()
                    } else {
                        Toast.makeText(context, "Please ensure all boxes have values", Toast.LENGTH_LONG).show()
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("UPDATE Customer BY ID")
            }
            Button(
                onClick = {
                    if (customerName.isNotEmpty()) {
                        customerList = dbHelper.searchCustomers(customerName)
                        if (customerList.isEmpty()){
                            Toast.makeText(context, "no customers named $customerName found", Toast.LENGTH_LONG).show()
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("SEARCH CUSTOMER NAME")
            }
            // PRINT ALL Customers Button
            Button(
                onClick = {
                    customerList = dbHelper.getAllCustomers() //
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("PRINT ALL CUSTOMERS")
            }
            // RESET DATABASE Button (Optional improvement)
            Button(
                onClick = {
                    val isSuccessful = dbHelper.deleteDB()
                    RecordReset()
                    val message =
                        if (isSuccessful) "Database successfully reset" else "Failed to reset database"
                    Toast.makeText(context, message, Toast.LENGTH_LONG).show()
                    customerList = emptyList() // Clear UI list
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color.Red),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("RESET DATABASE")
            }
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 16.dp),
                thickness = DividerDefaults.Thickness,
                color = DividerDefaults.color
            )
            // Student Record Display Area
            Text(
                text = "### Customers ###",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            // LazyColumn to display the list of customers (Replaces ScrollView + TextView)
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(customerList) { Customer: customer ->
                    Text(
                        text = Customer.toString(), // Uses overridden toString()
                        fontSize = 18.sp,
                        modifier = Modifier.padding(4.dp)
                    )
                }
            }
        }
    }
}

