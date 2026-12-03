/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package cc.cassian.trading;

/**
 *
 * @author gbl
 */
public interface AutoTrade {
    /** @return false if no further trade of this offer is possible (out of stock, no items, no room). */
    boolean trade(int tradeIndex);
}
