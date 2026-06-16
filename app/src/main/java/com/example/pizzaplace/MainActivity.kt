package com.example.pizzaplace

import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.ImageView
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlin.random.Random

class MainActivity : AppCompatActivity() {
    var pizzaCounter = 1 //quantity of pizza counter
    var size = 0.00 // holds size of pizza price
    var subtotal = 0.00 //holds subtotal
    var toppings = 0.00 //holds toppings price
    var deliveryfee = 0.00 //holds delivery fee
    var percentage = 0 //holds percentage value
    val setter = 0.00 //sets everything to 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.tips)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        reset() //reset function on click
        // seekbar for tip
        val seekbarLabel = findViewById<TextView>(R.id.seekBar_label)

        findViewById<SeekBar>(R.id.seekBarTip).setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                percentage = progress //progress changes = variable percentage
                seekbarLabel.text = "Tip: $progress%" //shows user percentage
                charges() //calculates charges
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {
            }
            override fun onStopTrackingTouch(seekBar: SeekBar?) {
            }
        })
    }
    fun pizzaClick(view: View) {
        val imageIdOfSelectedPizza = when (view.id) {
            R.id.pep -> R.drawable.pepperoni
            R.id.marg -> R.drawable.margherita
            R.id.bbg -> R.drawable.bbq_chicken
            R.id.haw -> R.drawable.hawaiian
            else -> R.drawable.pizza_crust
        }
        //changes image based on what user chose
        findViewById<ImageView>(R.id.pizza_image).setImageResource(imageIdOfSelectedPizza)
    }
    fun pizzaSize(view: View){
            val sizeOfPizza = when(view.id) {
                R.id.small -> 10.29
                R.id.med -> 12.59
                else -> 14.89
            }
            //what user chose becomes the size of the pizza
            size = sizeOfPizza

            charges()
    }
    fun pizzaQuantityButton(view: View){
        if  (view.id == R.id.plus){
            //increments
            pizzaCounter++
        } else {
            //decrements
            pizzaCounter--
        }
        //quantity starts at 1
        if (pizzaCounter < 1){
            pizzaCounter = 1
        }
        findViewById<TextView>(R.id.quantity).text = "$pizzaCounter" //changes text on pizza counter

        charges()
    }
    fun onCheckboxClicked(view: View) {
        val spinach = findViewById<CheckBox>(R.id.spinach)
        val olives = findViewById<CheckBox>(R.id.olives)
        val mushrooms = findViewById<CheckBox>(R.id.mushrooms)
        val tomatoes = findViewById<CheckBox>(R.id.tomatoes)

        //puts checkbox toppings in a list
        val toppingsList = listOf(tomatoes,mushrooms,olives,spinach)

        //uses count function to count how many are checked using isChecked
        val numchecked = toppingsList.count { it.isChecked }

        val pizzatypegroup = findViewById<RadioGroup>(R.id.myradiogroup)
        val pizzasizegroup = findViewById<RadioGroup>(R.id.radioGroup)

        //if radio groups are empty checkboxes cannot be selected
        if(pizzasizegroup.getCheckedRadioButtonId() == -1 && pizzatypegroup.getCheckedRadioButtonId() == -1 || pizzasizegroup.getCheckedRadioButtonId() == -1 || pizzatypegroup.getCheckedRadioButtonId() == -1) {
            val checkBox = view as CheckBox
                checkBox.isChecked = false

            Toast.makeText(this, "Please select pizza type and/or size to request toppings", Toast.LENGTH_SHORT).show()

            return
        }
        //multiplies num of toppings by price
        toppings = numchecked * 1.69
        charges()
    }

    fun delivery(view: View){
        val deliverySwitch = findViewById<Switch>(R.id.enable_switch)

        val switchText : String

        //if switch is on delivery fee is yes and 2
        if (deliverySwitch.isChecked){
            switchText = "Yes, $2.00"
            deliveryfee = 2.00
        }
        //else No and delivery fee = 0
        else{
            switchText = "No, $0.00"
            deliveryfee = 0.00
        }
        deliverySwitch.text = switchText
        charges()
    }

    fun charges()
    {
        //calculates subtotal
        subtotal = pizzaCounter * (size + toppings) + deliveryfee
        val formattedSubtotal: Double = String.format("%.2f",subtotal).toDouble()
        findViewById<TextView>(R.id.subtotal_text).text = "$$formattedSubtotal"

        //calculates tip
        val totalTip = subtotal * (percentage/100.0)
        val formattedTip: Double = String.format("%.2f",totalTip).toDouble()
        findViewById<TextView>(R.id.tipTextview).text = "$$formattedTip"

        //calcuates tax
        val tax = subtotal * (6.35/100.0)
        val formattedTax: Double = String.format("%.2f",tax).toDouble()
        findViewById<TextView>(R.id.taxTextView).text = "$$formattedTax"

        //calculates total
        val total = tax + subtotal + totalTip
        val formattedTotal: Double = String.format("%.2f",total).toDouble()
        findViewById<TextView>(R.id.totalPrice).text = "Total Price: $$formattedTotal"
    }

    fun reset(){
        //pizza crust image
        val firstImage = findViewById<ImageView>(R.id.pizza_image)
        firstImage.setImageResource(R.drawable.pizza_crust)

        //undo buttons
        findViewById<RadioGroup>(R.id.myradiogroup).clearCheck()
        findViewById<RadioGroup>(R.id.radioGroup).clearCheck()

        //deselects checkboxes
        val toppingsdeselction = listOf(R.id.tomatoes,R.id.mushrooms,R.id.olives,R.id.spinach)

        for(checkBoxId in toppingsdeselction){
            findViewById<CheckBox>(checkBoxId).isChecked = false
        }
        //reset switch
        val currentSwitch = findViewById<Switch>(R.id.enable_switch)

        var check_switch = currentSwitch.isChecked //checking if it is checked

        if (check_switch == true){//if it is set to false
            findViewById<Switch>(R.id.enable_switch).isChecked =  false
            currentSwitch.text = "No, $$setter"
        }

        //seekbar
        //sets percentage to 0
        percentage = 0
        //resets seekbar
        findViewById<SeekBar>(R.id.seekBarTip).progress = percentage

        //restart nums
         pizzaCounter = 1 //quantity of pizza counter
         size = 0.00 // holds size of pizza price
         subtotal = 0.00 //holds subtotal
         toppings = 0.00 //holds toppings price
         deliveryfee = 0.00 //holds delivery fee

        findViewById<TextView>(R.id.quantity).text = "$pizzaCounter"
        findViewById<Switch>(R.id.enable_switch).text = "No, $$deliveryfee"
        findViewById<TextView>(R.id.subtotal_text).text = "$$subtotal"
        findViewById<TextView>(R.id.tipTextview).text = "$$setter"
        findViewById<TextView>(R.id.totalPrice).text = "Total Price: $$setter"
        findViewById<TextView>(R.id.taxTextView).text = "$$setter"
    }
    fun resetButton(view: View){
        reset()
    }

    fun orderButton(view:View){
        val ordertime = Random.nextInt(10, 21) //in bound from 10 to 20 minutes for order time

        var message = ""

        val pizzatypegroup = findViewById<RadioGroup>(R.id.myradiogroup)
        val pizzasizegroup = findViewById<RadioGroup>(R.id.radioGroup)

        //if radio groups have nothing checked send toast message to user
        if(pizzasizegroup.getCheckedRadioButtonId() == -1 && pizzatypegroup.getCheckedRadioButtonId() == -1){
            message = "Please select pizza type and pizza size to submit an order"
        }
        else if (pizzasizegroup.getCheckedRadioButtonId() == -1){
            message = "Please select a pizza size to submit an order"
        }
        else if (pizzatypegroup.getCheckedRadioButtonId() == -1){
            message = "Please select pizza type to submit an order"
        }
        else {
            message = "Your order has been placed and should be ready in $ordertime minutes."
            reset()
        }
        //sends message based on situation
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()

    }

}
