/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.PaymentTransaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.ItemTicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateGiftsPlanConfirmationMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  31 */     (new ContextAssertions(context)).mandatory("transaction", TicketLiverpool.class)
/*  32 */       .mandatory("userName", String.class)
/*  33 */       .optional("giftsPlanReverse", Boolean.class)
/*  34 */       .optional("itemsGift", List.class);
/*     */ 
/*     */     
/*  37 */     if (!isMesaRegaloMessageRequired(context)) {
/*  38 */       return null;
/*     */     }
/*  40 */     int typeElectronicGift = -1;
/*     */     
/*  42 */     Boolean reverse = context.getBoolean("giftsPlanReverse", Boolean.FALSE);
/*     */ 
/*     */     
/*  45 */     if (reverse.booleanValue()) {
/*  46 */       vtolStoreMessage.setTipo_mensaje("4");
/*     */     } else {
/*  48 */       vtolStoreMessage.setTipo_mensaje("0");
/*     */     } 
/*     */     
/*  51 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */     
/*  53 */     if (ticketLiverpool.getGiftsPlan() != null) {
/*  54 */       typeElectronicGift = ticketLiverpool.getGiftsPlan().getTipoRegaloElectronico();
/*     */     }
/*     */ 
/*     */ 
/*     */     
/*  59 */     if (ticketLiverpool.getGiftsPlan() == null || ticketLiverpool.getGiftsPlan().getGiftsPlanReference() == null) {
/*  60 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  64 */     if (context.getBool("isFinishTransaction", false) || typeElectronicGift == 1 || context
/*     */       
/*  66 */       .getBool("isFirstTransaction", false)) {
/*  67 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  68 */       if (ticketLiverpool.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && storeOptions != null && 
/*  69 */         !storeOptions.isEnabledMesaRegaloMES()) {
/*  70 */         return null;
/*     */       }
/*  72 */       vtolStoreMessage.setCodigo_trasaccion("90");
/*     */     } else {
/*  74 */       vtolStoreMessage.setCodigo_trasaccion("89");
/*     */     } 
/*     */     
/*     */     try {
/*  78 */       String type = null;
/*     */       
/*  80 */       if (ticketLiverpool.getGiftsPlan() != null) {
/*  81 */         type = ticketLiverpool.getGiftsPlan().getTypePlan();
/*     */       }
/*     */ 
/*     */       
/*  85 */       if (context.getBool("isFirstTransaction", false)) {
/*  86 */         vtolStoreMessage.setStatusC("00");
/*  87 */       } else if (context.getBool("isFinishTransaction", false)) {
/*  88 */         if (type != null && type.equalsIgnoreCase("2")) {
/*  89 */           vtolStoreMessage.setStatusC("01");
/*     */         } else {
/*  91 */           vtolStoreMessage.setStatusC("00");
/*     */         }
/*     */       
/*  94 */       } else if (typeElectronicGift == 1) {
/*  95 */         vtolStoreMessage.setStatusC("01");
/*     */       } else {
/*  97 */         vtolStoreMessage.setStatusC("00");
/*     */       }
/*     */     
/* 100 */     } catch (Exception e) {
/* 101 */       this.logger.error("Error:" + e, e);
/*     */     } 
/*     */     
/* 104 */     String somsNumber = "";
/* 105 */     if (ticketLiverpool.getSomsOrder() != null)
/*     */     {
/*     */ 
/*     */       
/* 109 */       somsNumber = (ticketLiverpool.getSomsOrder().getSomsAccountNumber() != null && ticketLiverpool.getSomsOrder().getSomsAccountNumber().length() > 0) ? ticketLiverpool.getSomsOrder().getSomsAccountNumber() : "";
/*     */     }
/* 111 */     somsNumber = StringUtils.rightPad(somsNumber, 12, "0");
/*     */ 
/*     */     
/* 114 */     String mesaRegaloNumber = ticketLiverpool.getGiftsPlan().getGiftsPlanReference().toString();
/* 115 */     if (context.getBool("isFinishTransaction", false) || context
/* 116 */       .getBool("isFirstTransaction", false)) {
/* 117 */       mesaRegaloNumber = StringUtils.leftPad(mesaRegaloNumber, 12, "0");
/*     */     }
/* 119 */     mesaRegaloNumber = somsNumber + mesaRegaloNumber;
/*     */     
/* 121 */     vtolStoreMessage.setReferencia_ACC(mesaRegaloNumber);
/*     */     
/*     */     try {
/* 124 */       vtolStoreMessage
/* 125 */         .setInfo_gral_t2(createInfoGral2(context, typeElectronicGift, ticketLiverpool, vtolStoreMessage));
/* 126 */       vtolStoreMessage.setInfo_gral_t3(createInfoGral3(context, ticketLiverpool, vtolStoreMessage));
/* 127 */     } catch (Exception e) {
/* 128 */       this.logger.error("Error mensaje mesa de regalos: " + e, e);
/*     */     } 
/*     */     
/* 131 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/* 133 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 135 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean isMesaRegaloMessageRequired(Context context) {
/* 142 */     Boolean finishTransaction = context.getBoolean("isFinishTransaction", Boolean.FALSE);
/* 143 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/* 146 */     if (finishTransaction != null && finishTransaction.booleanValue()) {
/* 147 */       int transactionType = ticket.getAdditionalSubType().getCode();
/*     */ 
/*     */ 
/*     */       
/* 151 */       if (transactionType == TransactionSubtype.RETURN.getCode())
/*     */       {
/*     */         
/* 154 */         return false;
/*     */       }
/* 156 */       List payments = ticket.getPayments();
/* 157 */       if (payments != null) {
/*     */         
/* 159 */         Iterator i = payments.iterator();
/*     */         
/* 161 */         while (i.hasNext()) {
/* 162 */           PaymentTransaction payment = i.next();
/* 163 */           int paymentId = payment.getTender().getId().intValue();
/*     */           
/* 165 */           if (paymentId == ConstantsLiverpoolModel.TenderConstants.REGALO_ABIERTO.intValue())
/*     */           {
/*     */             
/* 168 */             return false;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 174 */     return (context.get("giftPlanBeneficiary") == null);
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral2(Context context, int typeElectronicGift, TicketLiverpool ticketLiverpool, VtolStoreMessage vtolStoreMessage) throws Exception {
/*     */     int lengthTrack2;
/* 180 */     String terminalCode = (String)context.get("terminalCode");
/* 181 */     String itemsField = "";
/*     */ 
/*     */     
/* 184 */     if (context.getBool("isFinishTransaction", false)) {
/*     */ 
/*     */       
/* 187 */       if ((ticketLiverpool.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_GIFTS_PLAN) && typeElectronicGift == 2) || typeElectronicGift == 3 || typeElectronicGift == 4) {
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */         
/* 193 */         String ticketNumber = String.valueOf(ticketLiverpool.getTransactionID().getTransactionNumber());
/*     */         
/* 195 */         terminalCode = StringUtils.leftPad(terminalCode, 4, "0");
/* 196 */         ticketNumber = StringUtils.leftPad(ticketNumber, 4, "0");
/*     */         
/* 198 */         List items = ticketLiverpool.getItems();
/*     */         
/* 200 */         ItemTicketLiverpool item = items.get(items.size() - 1);
/* 201 */         int cantidad = item.getQuantity().intValue();
/*     */         
/* 203 */         String itemCant = StringUtils.leftPad(String.valueOf(cantidad * 100), 4, "0");
/*     */         
/* 205 */         itemsField = terminalCode + ticketNumber + "0000" + terminalCode + ticketNumber + itemCant;
/*     */       } else {
/*     */         
/* 208 */         itemsField = getSaleItemsPlanConfirmation(context);
/*     */       }
/*     */     
/* 211 */     } else if (!context.getBool("isFirstTransaction", false)) {
/*     */       int largoItem, largoQty;
/*     */       
/* 214 */       Double qty = null;
/*     */       try {
/* 216 */         qty = Double.valueOf(((DecimalNumber)context.get("itemQty")).toString());
/* 217 */       } catch (Exception ex) {
/* 218 */         this.logger.error(ex, ex);
/*     */       } 
/* 220 */       if (qty == null) {
/* 221 */         qty = new Double(1.0D);
/*     */       }
/* 223 */       if (typeElectronicGift == 1 || vtolStoreMessage
/* 224 */         .getCodigo_trasaccion().equals("89")) {
/* 225 */         largoItem = 12;
/* 226 */         largoQty = 2;
/*     */       } else {
/* 228 */         largoItem = 12;
/* 229 */         largoQty = 6;
/* 230 */         qty = new Double((qty.intValue() * 100));
/*     */       } 
/* 232 */       int q = qty.intValue();
/* 233 */       itemsField = StringUtils.leftPad(
/* 234 */           StringUtils.right((String)context.get("itemBarcode"), largoItem), largoItem, "0");
/*     */ 
/*     */       
/* 237 */       itemsField = itemsField + StringUtils.leftPad(StringUtils.right(String.valueOf(q), largoQty), largoQty, "0");
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 242 */     if (vtolStoreMessage.getCodigo_trasaccion().equals("90")) {
/* 243 */       lengthTrack2 = 40;
/*     */     } else {
/* 245 */       lengthTrack2 = 38;
/*     */     } 
/*     */     
/* 248 */     itemsField = StringUtils.rightPad(itemsField, lengthTrack2 * 2, '0');
/*     */     
/* 250 */     return PackUtil.getPackedValue(itemsField, lengthTrack2, false);
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral3(Context context, TicketLiverpool ticketLiverpool, VtolStoreMessage vtolStoreMessage) throws Exception {
/*     */     char fillChar;
/*     */     int lengthTrack1;
/* 258 */     if (vtolStoreMessage.getCodigo_trasaccion().equals("90")) {
/* 259 */       fillChar = ' ';
/*     */     } else {
/* 261 */       fillChar = 'ÿ';
/*     */     } 
/*     */     
/* 264 */     String info = "";
/*     */     
/* 266 */     if (context.getBool("isFinishTransaction", false)) {
/* 267 */       String fatherSurname = ticketLiverpool.getGiftsPlan().getFatherSurname();
/* 268 */       if (fatherSurname == null) {
/* 269 */         fatherSurname = "none";
/*     */       }
/*     */       
/* 272 */       String motherSurname = ticketLiverpool.getGiftsPlan().getMotherSurname();
/* 273 */       if (motherSurname == null) {
/* 274 */         motherSurname = "";
/*     */       }
/*     */       
/* 277 */       String name = ticketLiverpool.getGiftsPlan().getName();
/* 278 */       if (name == null) {
/* 279 */         name = "none";
/*     */       }
/*     */       
/* 282 */       String email = ticketLiverpool.getGiftsPlan().getEmail();
/* 283 */       if (email == null) {
/* 284 */         email = "";
/*     */       }
/*     */       
/* 287 */       if (ticketLiverpool.getGiftsPlan().isEventOrganizer()) {
/* 288 */         info = ":";
/*     */       } else {
/* 290 */         info = fatherSurname.toUpperCase() + ":" + motherSurname.toUpperCase() + ":" + name.toUpperCase() + ":::" + email.toUpperCase() + ":";
/*     */       } 
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 296 */     if (vtolStoreMessage.getCodigo_trasaccion().equals("90")) {
/* 297 */       lengthTrack1 = 101;
/*     */     } else {
/* 299 */       lengthTrack1 = 103;
/*     */     } 
/* 301 */     return StringUtils.rightPad(StringUtils.left(info, lengthTrack1), lengthTrack1, fillChar)
/* 302 */       .getBytes("ISO-8859-1");
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateGiftsPlanConfirmationMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */