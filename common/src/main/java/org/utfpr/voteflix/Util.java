package org.utfpr.voteflix;

import java.util.HashMap;
import java.net.*;
import java.util.Enumeration;

import net.harawata.appdirs.AppDirs;
import net.harawata.appdirs.AppDirsFactory;
import java.nio.file.FileSystems;
import java.nio.file.Path;

public class Util {
    static public boolean isIpv4Address(String ip) {
        String ipv4Pattern = "^(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)(\\.(25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)){3}$";
        return ip.matches(ipv4Pattern);
    }

    static public HashMap<String, String> getIpv4Addresses() throws SocketException {
        HashMap<String, String> result = new HashMap<>();
        Enumeration<NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
        while (interfaces.hasMoreElements()) {
            NetworkInterface ni = interfaces.nextElement();
            Enumeration<InetAddress> addresses = ni.getInetAddresses();
            while (addresses.hasMoreElements()) {
                InetAddress addr = addresses.nextElement();
                String ip = addr.getHostAddress();
                if(isIpv4Address(ip))
                    result.put(ni.getName(), addr.getHostAddress());
            }
        }
        return result;
    }

    static public String getPath(String file) {
        AppDirs appDirs = AppDirsFactory.getInstance();
        Path path = FileSystems.getDefault().getPath(appDirs.getUserDataDir("voteflix", null, null), file);
        return path.toString();
    }
}
