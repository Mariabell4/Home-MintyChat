package com.example.mintychat;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class KontakAdapter extends RecyclerView.Adapter<KontakAdapter.KontakViewHolder> {

    private final List<KontakItem> daftarTampil;
    private final List<KontakItem> daftarSemua;

    public KontakAdapter(List<KontakItem> daftarAwal) {
        this.daftarTampil = new ArrayList<>(daftarAwal);
        this.daftarSemua = new ArrayList<>(daftarAwal);
    }

    public void tambahKontak(KontakItem itemBaru) {
        daftarSemua.add(itemBaru);
        daftarTampil.add(itemBaru);
        notifyItemInserted(daftarTampil.size() - 1);
    }

    public void filter(String kataKunci) {
        String query = kataKunci.trim().toLowerCase();
        daftarTampil.clear();
        if (query.isEmpty()) {
            daftarTampil.addAll(daftarSemua);
        } else {
            for (KontakItem item : daftarSemua) {
                if (item.getNama().toLowerCase().contains(query)
                        || item.getNegara().toLowerCase().contains(query)
                        || item.getPesanTerakhir().toLowerCase().contains(query)) {
                    daftarTampil.add(item);
                }
            }
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public KontakViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_kontak, parent, false);
        return new KontakViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull KontakViewHolder holder, int position) {
        KontakItem item = daftarTampil.get(position);
        holder.tvNamaKontak.setText(item.getNama());
        holder.tvPesanKontak.setText(
                item.getStatus() + " • " + item.getNegara() + " • " + item.getPesanTerakhir()
        );
        holder.itemView.setOnClickListener(v -> {
                    android.content.Intent intent = new android.content.Intent(v.getContext(), ChatDetailActivity.class);
                    intent.putExtra("EXTRA_KONTAK_NAMA", item.getNama());
                    intent.putExtra("EXTRA_KONTAK_STATUS", item.getStatus());
                    intent.putExtra("EXTRA_KONTAK_NOMOR", item.getPesanTerakhir());
                    v.getContext().startActivity(intent);}
        );

        String inisial = item.getNama().isEmpty() ? "?" : item.getNama().substring(0, 1).toUpperCase();
        holder.tvAvatar.setText(inisial);

        GradientDrawable badgeDrawable = new GradientDrawable();
        badgeDrawable.setShape(GradientDrawable.OVAL);
        int strokePx = (int) (2 * holder.itemView.getContext().getResources().getDisplayMetrics().density);
        badgeDrawable.setStroke(strokePx, Color.WHITE);

        if ("Online".equalsIgnoreCase(item.getStatus())) {
            badgeDrawable.setColor(Color.parseColor("#4CAF50"));
        } else {
            badgeDrawable.setColor(Color.parseColor("#9E9E9E"));
        }
        holder.vIndikatorStatus.setBackground(badgeDrawable);
    }

    @Override
    public int getItemCount() {
        return daftarTampil.size();
    }

    static class KontakViewHolder extends RecyclerView.ViewHolder {
        TextView tvAvatar, tvNamaKontak, tvPesanKontak;
        View vIndikatorStatus;

        KontakViewHolder(@NonNull View itemView) {
            super(itemView);
            tvAvatar = itemView.findViewById(R.id.tvAvatar);
            vIndikatorStatus = itemView.findViewById(R.id.vIndikatorStatus);
            tvNamaKontak = itemView.findViewById(R.id.tvNamaKontak);
            tvPesanKontak = itemView.findViewById(R.id.tvPesanKontak);
        }
    }
}
