package net.gbs.gbsassettracking.tools

import android.app.Dialog
import android.content.Context
import android.content.DialogInterface
import android.os.Bundle
import net.gbs.gbsassettracking.databinding.CustomMultibleChoiceDialogLayoutBinding

class MultipleChoiceDialog(private val context: Context,val titleText:String,val messageText:String,val positiveButtonText :String,val negativeButtonText:String,val onDialogButtonsClicked:OnDialogButtonsClicked) : Dialog(context) {
    private lateinit var binding: CustomMultibleChoiceDialogLayoutBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = CustomMultibleChoiceDialogLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)
        with(binding){
            title.text= titleText
            message.text = messageText
            positiveButton.text = positiveButtonText
            negativeButton.text = negativeButtonText
            positiveButton.setOnClickListener {
                onDialogButtonsClicked.onPositiveButtonClicked(this@MultipleChoiceDialog)
            }
            negativeButton.setOnClickListener {
                onDialogButtonsClicked.onNegativeButtonClicked(this@MultipleChoiceDialog)
            }
        }
    }
    interface OnDialogButtonsClicked{
        fun onPositiveButtonClicked(dialogInterface: DialogInterface)
        fun onNegativeButtonClicked(dialogInterface: DialogInterface)
    }
}