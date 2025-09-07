package com.fahim.C044_BEHRAMM_UMRIGAR;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.util.Log;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.fahim.C044_BEHRAMM_UMRIGAR.adapters.MessagesAdapter;
import com.fahim.C044_BEHRAMM_UMRIGAR.models.Message;
import com.fahim.C044_BEHRAMM_UMRIGAR.room.AppDatabase;
import com.fahim.C044_BEHRAMM_UMRIGAR.room.MessageEntity;
import com.google.ai.client.generativeai.GenerativeModel;
import com.google.ai.client.generativeai.type.GenerateContentResponse;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Executors;

import kotlin.coroutines.Continuation;
import kotlin.coroutines.CoroutineContext;
import kotlin.coroutines.EmptyCoroutineContext;

public class MainActivity extends AppCompatActivity {

    private static final int SPEECH_REQUEST_CODE = 101;
    private static final String PREFS_NAME = "GeminiPrefs";

    private EditText promptEditText;
    private ProgressBar progressBar;
    private MessagesAdapter adapter;
    private List<Message> messages;
    private AppDatabase db;

    @SuppressLint("NotifyDataSetChanged")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        promptEditText = findViewById(R.id.promptEditText);
        ImageButton submitPromptButton = findViewById(R.id.sendButton);
        ImageButton voiceButton = findViewById(R.id.voiceButton);
        progressBar = findViewById(R.id.progressBar);

        // SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        if (!prefs.contains("username")) {
            prefs.edit().putString("username", "Guest").apply();
        }
        String username = prefs.getString("username", "Guest");
        Toast.makeText(this, "Welcome back, " + username + "!", Toast.LENGTH_SHORT).show();

        // Room database
        db = AppDatabase.getDatabase(this);

        // Set EditText colors from theme for Dark Mode support
        promptEditText.setTextColor(ContextCompat.getColor(this, R.color.textPrimary));
        promptEditText.setHintTextColor(ContextCompat.getColor(this, R.color.textPrimary));

        // RecyclerView setup
        RecyclerView recyclerView = findViewById(R.id.recyclerMessages);
        messages = new ArrayList<>();
        adapter = new MessagesAdapter(messages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Load past messages from Room (in background)
        Executors.newSingleThreadExecutor().execute(() -> {
            List<MessageEntity> pastMessages = db.messageDao().getAllMessages();
            runOnUiThread(() -> {
                for (MessageEntity m : pastMessages) {
                    messages.add(new Message(m.text, m.isUser));
                }
                adapter.notifyDataSetChanged();
            });
        });

        // Create GenerativeModel
        GenerativeModel generativeModel = new GenerativeModel("gemini-2.0-flash",
                BuildConfig.API_KEY);

        // --- Send Button ---
        submitPromptButton.setOnClickListener(v -> sendMessage(recyclerView, generativeModel));

        // --- Voice Button ---
        voiceButton.setOnClickListener(v -> startVoiceInput());
    }

    // --- Function to send text message ---
    private void sendMessage(RecyclerView recyclerView, GenerativeModel model) {
        String prompt = promptEditText.getText().toString().trim();
        promptEditText.setError(null);

        if (prompt.isEmpty()) {
            promptEditText.setError(getString(R.string.field_cannot_be_empty));
            return;
        }

        // Add user message to RecyclerView
        Message userMessage = new Message(prompt, true);
        adapter.addMessage(userMessage);
        recyclerView.scrollToPosition(messages.size() - 1);

        // Save user message to Room (background thread)
        Executors.newSingleThreadExecutor().execute(() ->
                db.messageDao().insert(new MessageEntity(prompt, true)));

        promptEditText.setText("");
        progressBar.setVisibility(VISIBLE);

        // Call Gemini API
        model.generateContent(prompt, new Continuation<>() {
            @NonNull
            @Override
            public CoroutineContext getContext() {
                return EmptyCoroutineContext.INSTANCE;
            }

            @Override
            public void resumeWith(@NonNull Object o) {
                GenerateContentResponse response = (GenerateContentResponse) o;
                String responseString = response.getText();

                if (responseString == null) responseString = "(No response)";

                Log.d("GeminiResponse", responseString);

                String finalResponse = responseString;
                runOnUiThread(() -> {
                    progressBar.setVisibility(GONE);

                    // Add bot message
                    Message botMessage = new Message(finalResponse, false);
                    adapter.addMessage(botMessage);
                    recyclerView.scrollToPosition(messages.size() - 1);

                    // Save bot message to Room (background thread)
                    Executors.newSingleThreadExecutor().execute(() ->
                            db.messageDao().insert(new MessageEntity(finalResponse, false)));
                });
            }
        });
    }

    // --- Speech to Text ---
    private void startVoiceInput() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, getString(R.string.voice_input));

        try {
            startActivityForResult(intent, SPEECH_REQUEST_CODE);
        } catch (Exception e) {
            Toast.makeText(this, "Speech not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == SPEECH_REQUEST_CODE && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (result != null && !result.isEmpty()) {
                String spokenText = result.get(0);
                promptEditText.setText(spokenText);
            }
        }
    }
}
