/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.Discount;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.NumberUtils;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.math.BigDecimal;
/*     */ import java.util.Iterator;
/*     */ import java.util.Map;
/*     */ import java.util.Set;
/*     */ import java.util.TreeMap;
/*     */ import org.apache.commons.lang.CharUtils;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GeneratePaqueteriaMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  36 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  37 */       .mandatory("userName", String.class)
/*  38 */       .optional("paqueteriaReverse", Boolean.class);
/*     */     
/*  40 */     Boolean reverse = context.getBoolean("paqueteriaReverse", Boolean.FALSE);
/*     */     
/*  42 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/*  45 */     if (reverse.booleanValue()) {
/*  46 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */       
/*  48 */       String acc = "";
/*     */       
/*  50 */       if (StringUtils.isNotEmpty(ticket.getPaqueteriaOrderNumber())) {
/*  51 */         acc = ticket.getPaqueteriaOrderNumber();
/*     */       }
/*     */       
/*  54 */       ticket.addMessageError(Util.prepareMessageErrorForEJ(acc, vtolStoreMessage.getTipo_mensaje(), "4", context, "paymentReverse"));
/*     */     } else {
/*     */       
/*  57 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  60 */     vtolStoreMessage.setCodigo_trasaccion("84");
/*     */ 
/*     */     
/*  63 */     DecimalNumber total = ticket.getTotal().abs().newScale(2);
/*  64 */     vtolStoreMessage.setMonto_regular(total.toString().replaceAll("[.|,]", ""));
/*     */ 
/*     */     
/*  67 */     String userName = (String)context.get("userName");
/*  68 */     String operator = StringUtils.leftPad(userName, 8, "0");
/*     */ 
/*     */ 
/*     */     
/*  72 */     String store = "";
/*     */     
/*  74 */     if (ticket.getStoreCode() != null) {
/*     */       try {
/*  76 */         store = Integer.valueOf(ticket.getStoreCode()).toString();
/*  77 */       } catch (Exception exception) {}
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  82 */     if (ticket.getStoreKiosco() != null && ticket.getStoreKiosco().getCode() != null && !ticket.getStoreKiosco().getCode().equals("")) {
/*  83 */       this.logger.debug("StoreCodeOrig: " + store);
/*  84 */       this.logger.debug("storeCodeKioskoTck: " + ticket.getStoreKiosco().getCode());
/*  85 */       store = ticket.getStoreKiosco().getCode();
/*     */     } 
/*     */     
/*  88 */     store = StringUtils.leftPad(store, 4, "0");
/*     */     
/*  90 */     String indicadorHV = "0";
/*     */     
/*  92 */     if (ticket != null && ticket.getPayments() != null) {
/*     */       
/*  94 */       Iterator k = ticket.getPayments().iterator();
/*     */       
/*  96 */       while (k.hasNext()) {
/*  97 */         PaymentTransaction paymentTransaction = k.next();
/*  98 */         if (paymentTransaction.getAdditionalData().get("returnHipotecaVerdeSelected") != null) {
/*  99 */           indicadorHV = "1";
/*     */         }
/*     */       } 
/*     */     } 
/*     */     
/* 104 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */     
/* 107 */     store = Util.getStoreCodeInfoGral(store, slo.isTienda4DigitosInfoGralTerminos());
/*     */ 
/*     */     
/* 110 */     if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_CREACION_ORDEN_SL) || (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_OMNICANAL) && ticket.isTrxOms()) || ticket
/*     */       
/* 112 */       .isTrxOmsMkp())
/*     */     {
/* 114 */       indicadorHV = indicadorHV.equals("0") ? "2" : "3";
/*     */     }
/*     */     
/* 117 */     vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad(operator + store + indicadorHV, 15, "0"));
/*     */ 
/*     */     
/* 120 */     Map items = determineItems(ticket);
/*     */ 
/*     */     
/* 123 */     ByteArrayOutputStream track23 = new ByteArrayOutputStream(141);
/*     */ 
/*     */     
/*     */     try {
/* 127 */       String mesaRegaloONumeroTarjetaCDI = "";
/* 128 */       String festejado = "1";
/* 129 */       if (ticket.getGiftsPlan() != null) {
/* 130 */         if (ticket.getGiftsPlan().getGiftsPlanReference() != null) {
/* 131 */           mesaRegaloONumeroTarjetaCDI = ticket.getGiftsPlan().getGiftsPlanReference().toString();
/*     */         }
/*     */         
/* 134 */         if (ticket.getGiftsPlan().getEventoMES() != null && ticket.getGiftsPlan().getEventoMES().getEventId() != null) {
/* 135 */           mesaRegaloONumeroTarjetaCDI = ticket.getGiftsPlan().getEventoMES().getEventId();
/*     */         }
/*     */         
/* 138 */         if (ticket.getGiftsPlan().getRecipientIndex() != null) {
/* 139 */           festejado = ticket.getGiftsPlan().getRecipientIndex().toString();
/*     */         }
/* 141 */       } else if (ticket.getCdiPlan() != null && ticket.getCdiPlan().getNumeroTarjetaCDI() != null) {
/* 142 */         mesaRegaloONumeroTarjetaCDI = StringUtils.stripStart(ticket.getCdiPlan().getNumeroTarjetaCDI(), "0");
/*     */       } else {
/*     */         
/* 145 */         festejado = "0";
/*     */       } 
/*     */       
/* 148 */       track23.write(PackUtil.getPackedValue(festejado, 1, true));
/* 149 */       track23.write(PackUtil.getPackedValue(mesaRegaloONumeroTarjetaCDI, 5, true));
/*     */       
/* 151 */       Set entries = items.entrySet();
/* 152 */       int amount = entries.size();
/* 153 */       track23.write(PackUtil.getPackedValue(String.valueOf(amount), 1, true));
/*     */ 
/*     */       
/* 156 */       Iterator i = entries.iterator();
/* 157 */       while (i.hasNext()) {
/*     */         
/* 159 */         Map.Entry entry = i.next();
/*     */         
/* 161 */         String barcode = (String)entry.getKey();
/* 162 */         track23.write(PackUtil.getPackedValue(barcode, 5, true));
/* 163 */         ItemTicketLiverpool item = (ItemTicketLiverpool)entry.getValue();
/* 164 */         String qtyINT = "0001";
/* 165 */         String qtyDEC = "00";
/* 166 */         if (item.getQuantity() != null) {
/* 167 */           String qty = item.getQuantity().toString();
/* 168 */           String[] separado = qty.split("\\.");
/* 169 */           qtyINT = StringUtils.leftPad(String.valueOf(separado[0]), 4, "0");
/* 170 */           if (separado.length > 1) {
/* 171 */             qtyDEC = StringUtils.rightPad(String.valueOf(separado[1]), 2, "0");
/*     */           }
/*     */         } 
/* 174 */         track23.write(PackUtil.getPackedValue(qtyINT, 2, true));
/* 175 */         track23.write(PackUtil.getPackedValue(qtyDEC, 1, true));
/*     */         
/* 177 */         DecimalNumber price = item.getExtendedPrice();
/*     */         
/* 179 */         if (ticket.isTrxOms()) {
/* 180 */           for (Iterator r = ticket.getItems().iterator(); r.hasNext(); ) {
/* 181 */             ItemTicketLiverpool itemTicket = r.next();
/* 182 */             if (itemTicket.getBarcode().replaceFirst("^0*", "").equals(barcode.replaceFirst("^0*", ""))) {
/* 183 */               DecimalNumber priceDiscount = DecimalNumber.ZERO;
/* 184 */               if (itemTicket.getDiscounts() != null && itemTicket.getDiscounts().size() > 0) {
/* 185 */                 for (int k = 0; k < itemTicket.getDiscounts().size(); k++) {
/* 186 */                   Discount discountItem = itemTicket.getDiscounts().get(k);
/* 187 */                   priceDiscount = priceDiscount.add(discountItem.getDiscount());
/*     */                 } 
/*     */               }
/* 190 */               if (priceDiscount.greater(DecimalNumber.ZERO)) {
/* 191 */                 price = itemTicket.getOriginalExtendedPrice().sub(priceDiscount);
/*     */               }
/*     */               
/*     */               break;
/*     */             } 
/*     */           } 
/*     */         }
/*     */         
/* 199 */         BigDecimal bd = new BigDecimal(price.doubleValue());
/* 200 */         bd = bd.setScale(2, 4);
/*     */         
/* 202 */         String priceString = String.valueOf(bd.toString()).replaceAll("[.|,]", "");
/* 203 */         track23.write(PackUtil.getPackedValue(priceString, 5, true));
/*     */       } 
/*     */ 
/*     */       
/* 207 */       int cargar = 38 - track23.size();
/* 208 */       String character = null;
/* 209 */       if (cargar > 0) {
/* 210 */         character = CharUtils.toString(false);
/* 211 */         track23.write(StringUtils.repeat(character, cargar).getBytes("ISO-8859-1"));
/*     */       } 
/* 213 */       cargar = 141 - track23.size();
/* 214 */       if (cargar > 0) {
/* 215 */         character = CharUtils.toString('ÿ');
/* 216 */         track23.write(StringUtils.repeat(character, cargar).getBytes("ISO-8859-1"));
/*     */       } 
/*     */       
/* 219 */       vtolStoreMessage.setInfo_gral_t2(track23.toByteArray());
/* 220 */       vtolStoreMessage.setInfo_gral_t3((new ByteArrayOutputStream()).toByteArray());
/* 221 */     } catch (IOException e) {
/* 222 */       this.logger.error("Error mensaje paqueteria: " + e, e);
/* 223 */     } catch (Exception e) {
/* 224 */       this.logger.error("Error mensaje paqueteria: " + e, e);
/*     */     } 
/*     */     
/* 227 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 229 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 231 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private Map determineItems(TicketLiverpool ticket) {
/* 239 */     Map items = new TreeMap();
/*     */ 
/*     */     
/* 242 */     DecimalNumber total = ticket.getTotal();
/*     */ 
/*     */     
/* 245 */     DecimalNumber discounts = getDiscountsTotal(ticket);
/*     */ 
/*     */     
/* 248 */     total = total.add(discounts);
/*     */ 
/*     */     
/* 251 */     DecimalNumber factor = new DecimalNumber(0);
/* 252 */     if (discounts.doubleValue() > 0.0D) {
/* 253 */       factor = discounts.newScale(9).div(total);
/*     */     }
/*     */     
/* 256 */     Iterator i = ticket.getItemsWithoutAnnulled().iterator();
/* 257 */     while (i.hasNext()) {
/* 258 */       ItemTicketLiverpool item = i.next();
/*     */       
/* 260 */       if (item.getBarcode() != null && items.containsKey(item.getBarcode())) {
/* 261 */         ItemTicketLiverpool existentItem = (ItemTicketLiverpool)items.get(item.getBarcode());
/* 262 */         Double qty = NumberUtils.toDouble(existentItem.getQuantity().add(item.getQuantity()));
/* 263 */         existentItem.setQuantity(new DecimalNumber(qty.doubleValue())); continue;
/*     */       } 
/* 265 */       ItemTicketLiverpool newItem = new ItemTicketLiverpool();
/* 266 */       newItem.setQuantity(item.getQuantity());
/*     */       
/* 268 */       DecimalNumber price = item.getItem().getPrice().newScale();
/* 269 */       DecimalNumber discount = price.mul(factor).newScale();
/* 270 */       price = price.sub(discount);
/* 271 */       newItem.setExtendedPrice(price);
/*     */       
/* 273 */       if (item.getBarcode() != null) {
/* 274 */         items.put(item.getBarcode(), newItem); continue;
/*     */       } 
/* 276 */       items.put(item.getItem().getInternalCode(), newItem);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 281 */     return items;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private DecimalNumber getDiscountsTotal(TicketLiverpool ticket) {
/* 289 */     DecimalNumber total = new DecimalNumber(0);
/*     */     
/* 291 */     if (ticket.getDiscounts() != null) {
/* 292 */       Iterator i = ticket.getDiscounts().iterator();
/* 293 */       while (i.hasNext()) {
/* 294 */         Discount discount = i.next();
/*     */         
/* 296 */         total = total.add(discount.getDiscount());
/*     */       } 
/*     */     } 
/*     */     
/* 300 */     return total;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GeneratePaqueteriaMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */