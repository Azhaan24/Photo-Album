package com.project.myalbum;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.ImageDecoder;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.Toolbar;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.appbar.MaterialToolbar;

import java.io.ByteArrayOutputStream;
import java.io.IOException;

public class UpdateImageActivity extends AppCompatActivity {
    private ImageView imageViewUpdateImage;
    private EditText editTextUpdateTitle;
    private EditText editTextUpdateDescription;
    private Button buttonUpdateImage;
    private MaterialToolbar toolbarUpdateImage;

    private String title, description;
    private byte[] image;
    private int id;
    private ActivityResultLauncher<Intent> photoPickerResultLauncher;
    private Bitmap selectedImage;
    private Bitmap scaledImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_update_image);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.mainUpdateImage), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        imageViewUpdateImage = findViewById(R.id.imageViewUpdateImage);
        editTextUpdateTitle = findViewById(R.id.editTextUpdateTitle);
        editTextUpdateDescription = findViewById(R.id.editTextTextUpdateDescription);
        buttonUpdateImage = findViewById(R.id.buttonUpdate);
        toolbarUpdateImage = findViewById(R.id.toolbarUpdateImage);

        id = getIntent().getIntExtra("id",-1);
        title = getIntent().getStringExtra("title");
        description = getIntent().getStringExtra("description");
        image = getIntent().getByteArrayExtra("image");

        editTextUpdateTitle.setText(title);
        editTextUpdateDescription.setText(description);
        imageViewUpdateImage.setImageBitmap(BitmapFactory.decodeByteArray(image,0,image.length));

        registerActivityForPhotoPicker();

        imageViewUpdateImage.setOnClickListener(v ->{
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            photoPickerResultLauncher.launch(intent);
        });
        buttonUpdateImage.setOnClickListener(v -> {
            updateData();
        });
        toolbarUpdateImage.setNavigationOnClickListener(v->{
            finish();
        });


    }
    public void updateData(){
        if(id==-1){
            Toast.makeText(this,"There is a Problem!",Toast.LENGTH_SHORT).show();
        }
        else {
            String updatetitle = editTextUpdateTitle.getText().toString();
            String updatedescription = editTextUpdateDescription.getText().toString();

            Intent intent = new Intent();
            intent.putExtra("updatetitle",updatetitle);
            intent.putExtra("updatedescription",updatedescription);
            intent.putExtra("id",id);

            if(selectedImage == null){
                intent.putExtra("image",image);
            }
            else {

                ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
                scaledImage = makeSmall(selectedImage,300);
                scaledImage.compress(Bitmap.CompressFormat.PNG,50,outputStream);
                byte[] image = outputStream.toByteArray();


                intent.putExtra("image",image);
            }
            setResult(RESULT_OK,intent);
            finish();
        }
    }
    public void registerActivityForPhotoPicker(){
        photoPickerResultLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result ->{
            int resultCode = result.getResultCode();
            Intent data = result.getData();

            if(resultCode == RESULT_OK && data != null){
                Uri selectedImageUri = data.getData();
                if(selectedImageUri!=null){
                    try {
                        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q){
                            ImageDecoder.Source imageSource = ImageDecoder.createSource(getContentResolver(),selectedImageUri);
                            selectedImage = ImageDecoder.decodeBitmap(imageSource);
                        }
                        else {
                            selectedImage = MediaStore.Images.Media.getBitmap(getContentResolver(),selectedImageUri);
                        }
                        imageViewUpdateImage.setImageBitmap(selectedImage);
                    } catch (IOException e) {
                        throw new RuntimeException(e);
                    }
                }

            }
        });
    }
    public Bitmap makeSmall(Bitmap image,int maxSixe){
        int width = image.getWidth();
        int height = image.getHeight();
        float ratio = (float) width / (float) height;

        if(ratio>1){
            width = maxSixe;
            height = (int) (width / ratio);
        }
        else {
            height = maxSixe;
            width = (int) (height * ratio);
        }
        return Bitmap.createScaledBitmap(image,width,height,true);
    }
}