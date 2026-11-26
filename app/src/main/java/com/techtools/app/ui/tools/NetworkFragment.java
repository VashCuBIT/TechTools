package com.techtools.app.ui.tools;

import com.techtools.app.R;

import android.net.ConnectivityManager;
import android.net.LinkAddress;
import android.net.LinkProperties;
import android.net.Network;
import android.net.NetworkCapabilities;
import java.net.InetAddress;
import java.util.ArrayList;
import java.util.List;

public final class NetworkFragment extends InstrumentFragment {
    @Override protected void configure() {
        action("Atualizar diagnóstico", this::refresh);
    }

    @Override public void onResume() { super.onResume(); refresh(); }

    private void refresh() {
        ConnectivityManager manager = requireContext().getSystemService(ConnectivityManager.class);
        Network network = manager.getActiveNetwork();
        NetworkCapabilities caps = manager.getNetworkCapabilities(network);
        if (caps == null) {
            ui.reading.setText(R.string.network_offline);
            ui.detail.setText(R.string.network_reconnect);
            return;
        }
        List<String> types = new ArrayList<>();
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) types.add("Wi-Fi");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) types.add("Dados móveis");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) types.add("Ethernet");
        if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) types.add("VPN");
        ui.reading.setText(types.isEmpty() ? "Rede ativa" : String.join(" · ", types));
        StringBuilder details = new StringBuilder(caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                ? "Internet validada pelo Android" : "Acesso à internet sem confirmação");
        LinkProperties link = manager.getLinkProperties(network);
        if (link != null) {
            details.append("\n\nInterface: ").append(link.getInterfaceName());
            for (LinkAddress ip : link.getLinkAddresses()) details.append("\nIP: ").append(ip);
            for (InetAddress dns : link.getDnsServers()) details.append("\nDNS: ").append(dns.getHostAddress());
        }
        ui.detail.setText(details.toString());
    }
}
