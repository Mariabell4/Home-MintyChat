package com.example.mintychat;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class HomeActivity extends AppCompatActivity {

    private TextView tvKosong;
    private RecyclerView rvKontak;
    private KontakAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_home);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        View tabStory = findViewById(R.id.tabStory);
        if (tabStory != null) {
            tabStory.setOnClickListener(view ->
                    startActivity(new Intent(this, StoryActivity.class)));
        }
        String namaUser = getIntent().getStringExtra("EXTRA_NAMA");
        String negaraUser = getIntent().getStringExtra("EXTRA_NEGARA");

        TextView tvUserInfo = findViewById(R.id.tvUserInfo);
        tvUserInfo.setText("Akun: " + (namaUser != null && !namaUser.isEmpty() ? namaUser : "Pengguna")
                + (negaraUser != null && !negaraUser.isEmpty() ? " (" + negaraUser + ")" : ""));

        tvKosong = findViewById(R.id.tvKosong);
        rvKontak = findViewById(R.id.rvKontak);
        EditText etCariKontak = findViewById(R.id.etCariKontak);
        FloatingActionButton fabTambahKontak = findViewById(R.id.fabTambahKontak);


        adapter = new KontakAdapter(new ArrayList<>());
        rvKontak.setLayoutManager(new LinearLayoutManager(this));
        rvKontak.setAdapter(adapter);
        perbaruiTampilanKosong();

        fabTambahKontak.setOnClickListener(v -> tampilkanDialogTambahKontak());

        etCariKontak.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });


        findViewById(R.id.tabChat).setOnClickListener(v -> Toast.makeText(this, "Tab Chat", Toast.LENGTH_SHORT).show());
        findViewById(R.id.tabStory).setOnClickListener(v -> startActivity(new Intent(this, StoryActivity.class)));
        findViewById(R.id.tabCommunity).setOnClickListener(v -> startActivity(new Intent(this, CommunityActivity.class)));
        findViewById(R.id.tabCall).setOnClickListener(v -> startActivity(new Intent(this, CallActivity.class)));
        findViewById(R.id.tabProfile).setOnClickListener(v -> startActivity(new Intent(this, ProfileActivity.class)));
    }

    private int urutanStatusOtomatis = 0;

    private void tampilkanDialogTambahKontak() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int padding = (int) (16 * getResources().getDisplayMetrics().density);
        container.setPadding(padding, padding, padding, padding);

        Map<String, String> kodeNegaraKontak = new HashMap<>();
        kodeNegaraKontak.put("Indonesia", "+62 ");
        kodeNegaraKontak.put("Malaysia", "+60 ");
        kodeNegaraKontak.put("Singapura", "+65 ");
        kodeNegaraKontak.put("Jepang", "+81 ");
        kodeNegaraKontak.put("Korea Selatan", "+82 ");
        kodeNegaraKontak.put("Amerika Serikat", "+1 ");
        kodeNegaraKontak.put("Australia", "+61 ");

        String[] daftarNegara = kodeNegaraKontak.keySet().toArray(new String[0]);

        AutoCompleteTextView inputNegara = new AutoCompleteTextView(this);
        inputNegara.setHint("Pilih / ketik negara");
        inputNegara.setAdapter(new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                daftarNegara
        ));
        inputNegara.setThreshold(1);
        container.addView(inputNegara);

        EditText inputNomor = new EditText(this);
        inputNomor.setHint("Masukkan nomor telepon");
        inputNomor.setInputType(android.text.InputType.TYPE_CLASS_PHONE);
        container.addView(inputNomor);

        inputNegara.setOnItemClickListener((parent, view, position, id) -> {
            String negaraDipilih = (String) parent.getItemAtPosition(position);
            String prefix = kodeNegaraKontak.get(negaraDipilih);
            if (prefix != null) {
                inputNomor.setText(prefix);
                inputNomor.setSelection(prefix.length());
            }
        });

        new AlertDialog.Builder(this)
                .setTitle("Tambah Kontak Baru")
                .setView(container)
                .setPositiveButton("Simpan", (dialog, which) -> {
                    String negara = inputNegara.getText().toString().trim();
                    String nomor = inputNomor.getText().toString().trim();

                    if (negara.isEmpty() || nomor.isEmpty()) {
                        Toast.makeText(this, "Negara dan nomor telepon wajib diisi!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    String[] statusOtomatis = {"Online", "Offline"};
                    String statusMuncul = statusOtomatis[urutanStatusOtomatis % statusOtomatis.length];
                    urutanStatusOtomatis++;

                    adapter.tambahKontak(new KontakItem("Febrisa", negara, nomor, statusMuncul));
                    perbaruiTampilanKosong();
                })
                .setNegativeButton("Batal", null)
                .show();
    }

    private void perbaruiTampilanKosong() {
        if (adapter.getItemCount() == 0) {
            tvKosong.setVisibility(View.VISIBLE);
            rvKontak.setVisibility(View.GONE);
        } else {
            tvKosong.setVisibility(View.GONE);
            rvKontak.setVisibility(View.VISIBLE);
        }
    }
}
