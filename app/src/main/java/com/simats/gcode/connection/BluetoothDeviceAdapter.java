package com.simats.gcode.connection;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.simats.gcode.R;

import java.util.List;

public class BluetoothDeviceAdapter extends RecyclerView.Adapter<BluetoothDeviceAdapter.ViewHolder> {

    private final List<BluetoothDeviceModel> devices;
    private final OnDeviceConnectListener listener;

    public interface OnDeviceConnectListener {
        void onDeviceConnect(BluetoothDeviceModel device);
    }

    public BluetoothDeviceAdapter(List<BluetoothDeviceModel> devices, OnDeviceConnectListener listener) {
        this.devices = devices;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_bluetooth_device, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BluetoothDeviceModel device = devices.get(position);
        
        holder.deviceName.setText(device.getName() != null ? device.getName() : "Unknown Device");
        holder.deviceSignal.setText("Signal: " + device.getSignalStrength());
        
        holder.connectButton.setOnClickListener(v -> listener.onDeviceConnect(device));
    }

    @Override
    public int getItemCount() {
        return devices.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView deviceName;
        TextView deviceSignal;
        Button connectButton;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            deviceName = itemView.findViewById(R.id.device_name);
            deviceSignal = itemView.findViewById(R.id.device_signal);
            connectButton = itemView.findViewById(R.id.connect_button);
        }
    }
}