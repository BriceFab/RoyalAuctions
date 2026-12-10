package com.mystipixel.royalauctions.hooks;

import net.milkbowl.vault.economy.Economy;
import net.milkbowl.vault.economy.EconomyResponse;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.java.JavaPlugin;

/** Vault economy wrapper. Call from the main thread. */
public final class VaultHook {

    // Swapped on the main thread when a higher-priority provider registers after startup.
    private volatile Economy economy;

    public boolean setup() {
        if (Bukkit.getPluginManager().getPlugin("Vault") == null) {
            return false;
        }
        RegisteredServiceProvider<Economy> rsp = Bukkit.getServicesManager().getRegistration(Economy.class);
        announce(rsp);
        if (rsp == null) {
            return false;
        }
        this.economy = rsp.getProvider();
        return economy != null;
    }

    /** The current provider's name, or null before one is found. */
    public String providerName() {
        Economy current = economy;
        return current == null ? null : current.getName();
    }

    public boolean isReady() {
        return economy != null;
    }

    public double balance(OfflinePlayer player) {
        return economy.getBalance(player);
    }

    public boolean has(OfflinePlayer player, double amount) {
        return economy.has(player, amount);
    }

    public boolean withdraw(OfflinePlayer player, double amount) {
        EconomyResponse r = economy.withdrawPlayer(player, amount);
        return r.transactionSuccess();
    }

    public boolean deposit(OfflinePlayer player, double amount) {
        EconomyResponse r = economy.depositPlayer(player, amount);
        return r.transactionSuccess();
    }

    /** Digits the economy keeps after the decimal point, or -1 when it does not round. */
    public int fractionalDigits() {
        Economy current = economy;
        return current == null ? -1 : current.fractionalDigits();
    }

    /**
     * The economy's own text for the amount. An economy that keeps decimals but formats whole numbers would
     * show a 10.5 fee as "10"; such an amount is written out in full with the currency's name instead.
     */
    public String format(double amount) {
        Economy current = economy;
        if (current == null) {
            return String.format("%,.2f", amount);
        }
        String text = current.format(amount);
        double whole = Math.floor(amount);
        if (Double.isFinite(amount) && amount != whole && text != null && text.equals(current.format(whole))) {
            String name = current.currencyNamePlural();
            String exact = new java.text.DecimalFormat("#,##0.######").format(amount);
            return name == null || name.isBlank() ? exact : exact + " " + name;
        }
        return text;
    }

    // the economy last named in the log, so a provider is announced once and again only when it changes
    private Economy announced;

    private void announce(RegisteredServiceProvider<Economy> rsp) {
        Economy found = rsp == null ? null : rsp.getProvider();
        if (found != null && found != announced) {
            announced = found;
            JavaPlugin.getProvidingPlugin(getClass()).getLogger()
                    .info("Using Vault economy '" + found.getName() + "' from " + rsp.getPlugin().getName() + ".");
        }
    }
}
