/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package model;

/**
 * One row of a report: the item, how many, and the amount.
 *
 * @author abhas
 */
public class ReportRow {

    private String item;
    private int count;
    private String amount;

    public ReportRow(String item, int count, String amount) {
        this.item = item;
        this.count = count;
        this.amount = amount;
    }

    public String getItem() { return item; }
    public void setItem(String item) { this.item = item; }

    public int getCount() { return count; }
    public void setCount(int count) { this.count = count; }

    public String getAmount() { return amount; }
    public void setAmount(String amount) { this.amount = amount; }
}