/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.comm.GenerateVtolStoreMessageRule;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.VtolStoreMessage;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.IOException;
/*     */ import java.util.Iterator;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateAbonoEWalletMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   private static final String TIPO_ABONO_MONEDERO = "98";
/*     */   private static final String TIPO_REGALO_ELECTRONICO = "95";
/*     */   private static final String TIPO_MONEDERO_VW = "01";
/*     */   private static final String TIPO_MONEDERO_INSTITUCIONAL = "98";
/*     */   private static final String TIPO_MONEDERO_VIRTUAL = "99";
/*     */   
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  36 */     (new ContextAssertions(context)).optional("account", String.class)
/*  37 */       .optional("paymentAmount", DecimalNumber.class)
/*  38 */       .optional("rejectedTransaction", Boolean.class)
/*  39 */       .optional("storeOptions", StoreLiverpoolOptions.class);
/*     */     
/*  41 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/*  43 */     boolean reverse = context.getBool("rejectedTransaction", false);
/*  44 */     boolean reverse02 = context.getBool("rejectedTransaction02", false);
/*     */ 
/*     */     
/*  47 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  49 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  51 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  53 */     if (inputDTO == null && ticket != null && ticket.getInputDTO() != null) {
/*  54 */       inputDTO = ticket.getInputDTO();
/*     */     }
/*     */ 
/*     */     
/*  58 */     vtolStoreMessage.setTipo_mensaje("0");
/*  59 */     if (reverse) {
/*  60 */       vtolStoreMessage.setTipo_mensaje("4");
/*  61 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */     } 
/*     */ 
/*     */     
/*  65 */     Integer accountTypeMonedero = null;
/*     */     
/*  67 */     if (ticket != null && ticket.getMonederoRobustecidoAccountType() != null) {
/*  68 */       accountTypeMonedero = ticket.getMonederoRobustecidoAccountType();
/*     */     } else {
/*  70 */       accountTypeMonedero = (Integer)context.get("accountTypeMonedero");
/*     */     } 
/*     */     
/*  73 */     if (accountTypeMonedero == null) {
/*  74 */       accountTypeMonedero = ticket.getMonederoAccountType();
/*     */     }
/*     */     
/*  77 */     if (storeOptions.isEnabledMonederoRobustecido() && accountTypeMonedero != null && context
/*  78 */       .get("accountVirtual") == null) {
/*  79 */       if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/*  80 */         .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/*  81 */         vtolStoreMessage.setCodigo_trasaccion("35");
/*     */       } else {
/*  83 */         vtolStoreMessage.setCodigo_trasaccion("25");
/*     */       } 
/*     */       try {
/*  86 */         vtolStoreMessage.setTrack2(parseTrack2(inputDTO.getTrack2()));
/*  87 */         vtolStoreMessage.setInfo_gral_t3(parseTrack1(inputDTO));
/*  88 */       } catch (Exception e) {
/*  89 */         this.logger.error("Error:: " + e, e);
/*     */       } 
/*     */     } else {
/*  92 */       vtolStoreMessage.setCodigo_trasaccion("52");
/*     */     } 
/*     */     
/*  95 */     if (reverse02) {
/*  96 */       if (Util.isNewFunctionMonedero(storeOptions.isEnabledMonederoRobustecido(), accountTypeMonedero)) {
/*  97 */         if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/*  98 */           .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/*  99 */           vtolStoreMessage.setCodigo_trasaccion("33");
/*     */         } else {
/* 101 */           vtolStoreMessage.setCodigo_trasaccion("23");
/*     */         } 
/*     */         
/*     */         try {
/* 105 */           vtolStoreMessage.setTrack2(inputDTO.getTrack2());
/* 106 */           vtolStoreMessage.setCvv2(inputDTO.getCvv2());
/* 107 */           vtolStoreMessage.setInfo_gral_t3(inputDTO.getTrack1());
/* 108 */         } catch (Exception e) {
/* 109 */           this.logger.error("Error:: " + e, e);
/*     */         } 
/*     */       } else {
/* 112 */         vtolStoreMessage.setCodigo_trasaccion("2");
/*     */       } 
/*     */     }
/*     */     
/* 116 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */ 
/*     */     
/* 119 */     if (context.get("paymentAmountVirtual") != null) {
/* 120 */       amount = (DecimalNumber)context.get("paymentAmountVirtual");
/*     */     }
/*     */     
/* 123 */     vtolStoreMessage.setMonto_regular(amount.newScale().toString().replaceAll("[.|,]", ""));
/*     */     
/* 125 */     String account = (String)context.get("accountEWallet");
/*     */     
/* 127 */     if (ticket != null && ticket.getMonederoElectronicoEmision() != null) {
/* 128 */       account = ticket.getMonederoElectronicoEmision();
/*     */     }
/*     */ 
/*     */     
/* 132 */     if (context.get("accountVirtual") != null) {
/* 133 */       account = (String)context.get("accountVirtual");
/*     */     }
/*     */ 
/*     */     
/* 137 */     if (context.getBoolean("txVoidFlag", Boolean.FALSE).booleanValue()) {
/* 138 */       account = "";
/* 139 */       context.put("account", account);
/*     */     } 
/*     */     
/* 142 */     vtolStoreMessage.setReferencia_ACC(account.replaceFirst("^0*", ""));
/*     */     
/*     */     try {
/* 145 */       vtolStoreMessage.setInfo_gral_t2(createInfoGral2(context, vtolStoreMessage));
/* 146 */     } catch (IOException e) {
/* 147 */       this.logger.error("Error:: " + e, e);
/* 148 */     } catch (Exception e) {
/* 149 */       this.logger.error("Error:: " + e, e);
/*     */     } 
/*     */     
/* 152 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 154 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral2(Context context, VtolStoreMessage vtolStoreMessage) throws Exception {
/* 159 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */     
/* 161 */     if (context.get("paymentAmountVirtual") != null) {
/* 162 */       amount = (DecimalNumber)context.get("paymentAmountVirtual");
/*     */     }
/* 164 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 165 */     Boolean isPromo = context.getBoolean("isAbonoPromo", Boolean.FALSE);
/* 166 */     String tipoMonedero = null;
/* 167 */     String campoDe38 = "";
/* 168 */     if (ticket != null) {
/* 169 */       String userName = (String)context.get("userName", "");
/*     */       
/* 171 */       campoDe38 = campoDe38 + StringUtils.leftPad(userName, 8, '0');
/*     */       
/* 173 */       String ticketNumber = ticket.getDocNumber();
/*     */ 
/*     */       
/* 176 */       ticketNumber = StringUtils.leftPad(String.valueOf(ticketNumber), 4, '0');
/* 177 */       campoDe38 = campoDe38 + ticketNumber;
/*     */       
/* 179 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 180 */       if (!isPromo.booleanValue()) {
/* 181 */         if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_VW)) {
/* 182 */           tipoMonedero = "01";
/* 183 */         } else if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) || ticket
/* 184 */           .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) {
/* 185 */           tipoMonedero = "98";
/* 186 */         } else if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getTypePlan() != null && (ticket
/* 187 */           .getGiftsPlan().getTypePlan().equalsIgnoreCase("2") || ticket
/* 188 */           .getGiftsPlan().getTypePlan().equalsIgnoreCase("3"))) {
/* 189 */           tipoMonedero = "95";
/* 190 */         } else if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL)) {
/* 191 */           tipoMonedero = "98";
/* 192 */         } else if (ticket.isVirtualSplit()) {
/* 193 */           tipoMonedero = "99";
/*     */         } 
/* 195 */         campoDe38 = campoDe38 + tipoMonedero;
/*     */       } 
/* 197 */       if (tipoMonedero == null || isPromo.booleanValue()) {
/* 198 */         int lenght = storeOptions.getMonederoDefaultTypePromotion().length();
/* 199 */         if (lenght > 2) {
/* 200 */           lenght -= 2;
/* 201 */           campoDe38 = campoDe38 + storeOptions.getMonederoDefaultTypePromotion().substring(lenght);
/*     */         } else {
/* 203 */           campoDe38 = campoDe38 + storeOptions.getMonederoDefaultTypePromotion();
/*     */         } 
/*     */       } 
/*     */       
/* 207 */       if (isPromo.booleanValue() && ticket.getItems() != null && ticket.getItems().size() > 0) {
/*     */ 
/*     */         
/* 210 */         String merchandiseHierarchy = "0000";
/* 211 */         for (Iterator it = ticket.getItems().iterator(); it.hasNext(); ) {
/* 212 */           ItemTicket itemTicket = it.next();
/* 213 */           if (itemTicket.getLoyaltyBenefits() != null && itemTicket.getLoyaltyBenefits().size() > 0) {
/* 214 */             merchandiseHierarchy = StringUtils.leftPad(itemTicket.getMerchandiseHierarchy(), 4, "0");
/* 215 */             if (merchandiseHierarchy.length() > 4) {
/* 216 */               merchandiseHierarchy = merchandiseHierarchy.substring(0, 4);
/*     */             }
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */         
/* 223 */         if (ticket.isVirtualSplit()) {
/* 224 */           merchandiseHierarchy = StringUtils.leftPad(((ItemTicket)ticket.getItems().get(0)).getMerchandiseHierarchy(), 4, "0");
/*     */         }
/*     */         
/* 227 */         campoDe38 = campoDe38 + merchandiseHierarchy;
/*     */       } else {
/*     */         
/* 230 */         campoDe38 = campoDe38 + "0000";
/*     */       } 
/*     */     } 
/*     */     
/* 234 */     if (amount != null) {
/*     */       
/* 236 */       boolean reverse02 = context.getBool("rejectedTransaction02", false);
/*     */ 
/*     */ 
/*     */       
/* 240 */       if (amount.doubleValue() > 0.0D && !reverse02) {
/* 241 */         String cleanImport = amount.newScale().toString().replaceAll("[.|,]", "");
/* 242 */         campoDe38 = campoDe38 + StringUtils.leftPad(cleanImport, 8, "0");
/*     */       } else {
/* 244 */         campoDe38 = campoDe38 + StringUtils.leftPad("", 8, "0");
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 249 */     campoDe38 = createAdditionalInfoGral2(campoDe38, ticket, vtolStoreMessage, context);
/*     */     
/* 251 */     return PackUtil.getPackedValue(StringUtils.rightPad(campoDe38, 76, "0"), 38, true);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateAbonoEWalletMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */