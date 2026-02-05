/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.ItemTicket;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateAbonoMonederoMessageRule
/*     */   extends GenerateVtolStoreMessageRule
/*     */ {
/*     */   private static final String TIPO_ABONO_MONEDERO = "98";
/*     */   private static final String TIPO_REGALO_ELECTRONICO = "95";
/*     */   private static final String TIPO_MONEDERO_VW = "01";
/*     */   private static final String TIPO_MONEDERO_INSTITUCIONAL = "98";
/*     */   private static final String TIPO_MONEDERO_VIRTUAL = "99";
/*     */   
/*     */   protected String doItMessage(Context context, VtolStoreMessage vtolStoreMessage) {
/*  44 */     (new ContextAssertions(context)).optional("account", String.class)
/*  45 */       .optional("paymentAmount", DecimalNumber.class)
/*  46 */       .optional("rejectedTransaction", Boolean.class)
/*  47 */       .optional("storeOptions", StoreLiverpoolOptions.class);
/*     */     
/*  49 */     vtolStoreMessage.setConsecutivo_debito("1");
/*     */     
/*  51 */     boolean reverse = context.getBool("rejectedTransaction", false);
/*  52 */     boolean reverse02 = context.getBool("rejectedTransaction02", false);
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  57 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  59 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */     
/*  61 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */ 
/*     */     
/*  65 */     boolean isEWallet = ((context.getBool("isEWallet", false) || context.get("profileAtgEWallet") != null || ticket.getProfileAtgWallet() != null) && storeOptions.isElectronicWallet());
/*     */     
/*  67 */     if (ticket.getProfileAtgWallet() != null) {
/*  68 */       context.put("profileAtgEWallet", ticket.getProfileAtgWallet());
/*  69 */       context.put("idTokenEWallet", ticket.getIdTokenEwallet());
/*  70 */       context.put("optEWallet", ticket.getOptWallet());
/*     */     } 
/*     */     
/*  73 */     if (inputDTO == null && ticket != null && ticket.getInputDTO() != null) {
/*  74 */       inputDTO = ticket.getInputDTO();
/*     */     }
/*     */ 
/*     */     
/*  78 */     vtolStoreMessage.setTipo_mensaje("0");
/*  79 */     if (reverse) {
/*  80 */       vtolStoreMessage.setTipo_mensaje("4");
/*  81 */       context.put("vtolStoreCreateEJReverse", Boolean.TRUE);
/*     */     } 
/*     */ 
/*     */     
/*  85 */     Integer accountTypeMonedero = (Integer)context.get("accountTypeMonedero");
/*     */     
/*  87 */     if (ticket != null && ticket.getMonederoRobustecidoAccountType() != null) {
/*  88 */       accountTypeMonedero = ticket.getMonederoRobustecidoAccountType();
/*     */     }
/*     */     
/*  91 */     if (accountTypeMonedero == null && ticket != null) {
/*  92 */       accountTypeMonedero = ticket.getMonederoAccountType();
/*     */     }
/*     */     
/*  95 */     boolean isMonederoWeb = (storeOptions.isElectronicWallet() && ticket != null && ticket.getMonederoInputType() != null && EntryMethodLiverpoolData.valueOf(ticket.getMonederoInputType()).is(EntryMethodLiverpoolData.WEB));
/*  96 */     if (!isMonederoWeb && storeOptions.isEnabledMonederoRobustecido() && accountTypeMonedero != null && context
/*  97 */       .get("accountVirtual") == null) {
/*  98 */       if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/*  99 */         .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/* 100 */         vtolStoreMessage.setCodigo_trasaccion("35");
/*     */       } else {
/* 102 */         vtolStoreMessage.setCodigo_trasaccion("25");
/*     */       } 
/*     */       try {
/* 105 */         vtolStoreMessage.setTrack2(parseTrack2(inputDTO.getTrack2()));
/* 106 */         vtolStoreMessage.setInfo_gral_t3(parseTrack1(inputDTO));
/* 107 */       } catch (Exception e) {
/* 108 */         this.logger.error("Error:: " + e, e);
/*     */       } 
/*     */     } else {
/* 111 */       vtolStoreMessage.setCodigo_trasaccion("52");
/*     */     } 
/*     */     
/* 114 */     if (context.getBool("isEWalletAbono")) {
/* 115 */       vtolStoreMessage.setCodigo_trasaccion("52");
/*     */     }
/* 117 */     if (reverse02) {
/* 118 */       if (Util.isNewFunctionMonedero(storeOptions.isEnabledMonederoRobustecido(), accountTypeMonedero)) {
/* 119 */         if (accountTypeMonedero.compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_DILISA) == 0 || accountTypeMonedero
/* 120 */           .compareTo(ConstantsLiverpool.AccountTypeMonedero.MONEDERO_LPC) == 0) {
/* 121 */           vtolStoreMessage.setCodigo_trasaccion("33");
/*     */         } else {
/* 123 */           vtolStoreMessage.setCodigo_trasaccion("23");
/*     */         } 
/*     */         
/*     */         try {
/* 127 */           vtolStoreMessage.setTrack2(inputDTO.getTrack2());
/* 128 */           vtolStoreMessage.setCvv2(inputDTO.getCvv2());
/* 129 */           vtolStoreMessage.setInfo_gral_t3(inputDTO.getTrack1());
/* 130 */         } catch (Exception e) {
/* 131 */           this.logger.error("Error:: " + e, e);
/*     */         } 
/*     */       } else {
/* 134 */         vtolStoreMessage.setCodigo_trasaccion("2");
/*     */       } 
/*     */     }
/*     */     
/* 138 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/* 139 */     this.logger.error("GenerateAbonoMonederoMessageRule - PAYMENT_AMOUNT: " + amount);
/*     */ 
/*     */     
/* 142 */     if (context.get("paymentAmountVirtual") != null) {
/* 143 */       amount = (DecimalNumber)context.get("paymentAmountVirtual");
/* 144 */       this.logger.error("GenerateAbonoMonederoMessageRule - Asigna PAYMENT_AMOUNT a amount : " + amount);
/*     */     } 
/*     */     
/* 147 */     if (amount == null && ticket.getMonederoElectronicoEmision() != null && ticket.getMontoAbonar() != null) {
/* 148 */       amount = ticket.getMontoAbonar();
/* 149 */       this.logger.error("GenerateAbonoMonederoMessageRule - IF de Monto nulo y getMonederoElectronicEmision no es nulo y getMonederoAbonar no es nulo asigna : " + amount);
/* 150 */     } else if (amount == null && ticket.getMonederoElectronicoEmision() != null && ticket.getTotal() != null) {
/* 151 */       amount = ticket.getTotal();
/* 152 */       this.logger.error("GenerateAbonoMonederoMessageRule - ELSE de Monto nulo y getMonederoElectronicEmision no es nulo y getMonederoAbonar no es nulo asigna : " + amount);
/*     */     } 
/*     */ 
/*     */     
/* 156 */     if (amount == null) {
/* 157 */       amount = DecimalNumber.ZERO;
/* 158 */       this.logger.error("GenerateAbonoMonederoMessageRule - Monto Es null : " + amount);
/*     */     } 
/*     */     
/* 161 */     vtolStoreMessage.setMonto_regular(amount.newScale().toString().replaceAll("[.|,]", ""));
/*     */     
/* 163 */     String account = (String)context.get("account");
/*     */     
/* 165 */     if (ticket != null && ticket.getMonederoElectronicoEmision() != null) {
/* 166 */       account = ticket.getMonederoElectronicoEmision();
/*     */     }
/*     */ 
/*     */     
/* 170 */     if (context.get("accountVirtual") != null) {
/* 171 */       account = (String)context.get("accountVirtual");
/*     */     }
/*     */ 
/*     */     
/* 175 */     if (context.getBoolean("txVoidFlag", Boolean.FALSE).booleanValue()) {
/* 176 */       account = "";
/* 177 */       context.put("account", account);
/*     */     } 
/* 179 */     this.logger.debug("isEWallet:" + isEWallet);
/* 180 */     if (isEWallet) {
/* 181 */       if (!reverse) {
/* 182 */         vtolStoreMessage.setReferencia_ACC(StringUtils.leftPad("", 24, "0"));
/* 183 */         vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("00000000008", 15, "0"));
/*     */       } else {
/* 185 */         String idTokenWallet = (String)context.get("idTokenEWallet");
/* 186 */         vtolStoreMessage.setReferencia_ACC(StringUtils.leftPad(idTokenWallet, 24, "0"));
/* 187 */         vtolStoreMessage.setInfo_gral_terminos(StringUtils.rightPad("0", 15, "0"));
/*     */       } 
/*     */       
/*     */       try {
/* 191 */         vtolStoreMessage.setInfo_gral_t3(generateInfoGralT3eWallet(context, StringUtils.leftPad(vtolStoreMessage.getCodigo_trasaccion(), 2, "0")));
/* 192 */       } catch (IOException e) {
/* 193 */         this.logger.error("Error:: " + e, e);
/* 194 */       } catch (Exception e) {
/* 195 */         this.logger.error("Error:: " + e, e);
/*     */       } 
/*     */     } else {
/* 198 */       vtolStoreMessage.setReferencia_ACC(account.replaceFirst("^0*", ""));
/*     */     } 
/*     */     
/*     */     try {
/* 202 */       vtolStoreMessage.setInfo_gral_t2(createInfoGral2(context, vtolStoreMessage));
/* 203 */     } catch (IOException e) {
/* 204 */       this.logger.error("Error:: " + e, e);
/* 205 */     } catch (Exception e) {
/* 206 */       this.logger.error("Error:: " + e, e);
/*     */     } 
/*     */     
/* 209 */     super.doItMessage(context, vtolStoreMessage);
/*     */     
/* 211 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private byte[] createInfoGral2(Context context, VtolStoreMessage vtolStoreMessage) throws Exception {
/* 216 */     DecimalNumber amount = (DecimalNumber)context.get("paymentAmount");
/*     */     
/* 218 */     if (context.get("paymentAmountVirtual") != null) {
/* 219 */       amount = (DecimalNumber)context.get("paymentAmountVirtual");
/*     */     }
/* 221 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 222 */     Boolean isPromo = context.getBoolean("isAbonoPromo", Boolean.FALSE);
/* 223 */     String tipoMonedero = null;
/* 224 */     String campoDe38 = "";
/* 225 */     if (ticket != null) {
/* 226 */       String userName = (String)context.get("userName", "");
/*     */       
/* 228 */       campoDe38 = campoDe38 + StringUtils.leftPad(userName, 8, '0');
/*     */       
/* 230 */       String ticketNumber = ticket.getDocNumber();
/*     */ 
/*     */       
/* 233 */       ticketNumber = StringUtils.leftPad(String.valueOf(ticketNumber), 4, '0');
/* 234 */       campoDe38 = campoDe38 + ticketNumber;
/*     */       
/* 236 */       StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/* 237 */       if (!isPromo.booleanValue()) {
/* 238 */         if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_VW)) {
/* 239 */           tipoMonedero = "01";
/* 240 */         } else if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) || ticket
/* 241 */           .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) {
/* 242 */           tipoMonedero = "98";
/* 243 */         } else if (ticket.getGiftsPlan() != null && ticket.getGiftsPlan().getTypePlan() != null && (ticket
/* 244 */           .getGiftsPlan().getTypePlan().equalsIgnoreCase("2") || ticket
/* 245 */           .getGiftsPlan().getTypePlan().equalsIgnoreCase("3"))) {
/* 246 */           tipoMonedero = "95";
/* 247 */         } else if (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL)) {
/* 248 */           tipoMonedero = "98";
/* 249 */         } else if (ticket.isVirtualSplit()) {
/* 250 */           tipoMonedero = "99";
/*     */         } 
/* 252 */         campoDe38 = campoDe38 + tipoMonedero;
/*     */       } 
/* 254 */       if (tipoMonedero == null || isPromo.booleanValue()) {
/* 255 */         int lenght = storeOptions.getMonederoDefaultTypePromotion().length();
/* 256 */         if (lenght > 2) {
/* 257 */           lenght -= 2;
/* 258 */           campoDe38 = campoDe38 + storeOptions.getMonederoDefaultTypePromotion().substring(lenght);
/*     */         } else {
/* 260 */           campoDe38 = campoDe38 + storeOptions.getMonederoDefaultTypePromotion();
/*     */         } 
/*     */       } 
/*     */       
/* 264 */       if (isPromo.booleanValue() && ticket.getItems() != null && ticket.getItems().size() > 0) {
/*     */ 
/*     */         
/* 267 */         String merchandiseHierarchy = "0000";
/* 268 */         for (Iterator it = ticket.getItems().iterator(); it.hasNext(); ) {
/* 269 */           ItemTicket itemTicket = it.next();
/* 270 */           if (itemTicket.getLoyaltyBenefits() != null && itemTicket.getLoyaltyBenefits().size() > 0) {
/* 271 */             merchandiseHierarchy = StringUtils.leftPad(itemTicket.getMerchandiseHierarchy(), 4, "0");
/* 272 */             if (merchandiseHierarchy.length() > 4) {
/* 273 */               merchandiseHierarchy = merchandiseHierarchy.substring(0, 4);
/*     */             }
/*     */             
/*     */             break;
/*     */           } 
/*     */         } 
/*     */         
/* 280 */         if (ticket.isVirtualSplit()) {
/* 281 */           merchandiseHierarchy = StringUtils.leftPad(((ItemTicket)ticket.getItems().get(0)).getMerchandiseHierarchy(), 4, "0");
/*     */         }
/* 283 */         campoDe38 = campoDe38 + merchandiseHierarchy;
/*     */       } else {
/* 285 */         campoDe38 = campoDe38 + "0000";
/*     */       } 
/*     */     } 
/*     */     
/* 289 */     if (amount != null) {
/* 290 */       boolean reverse02 = context.getBool("rejectedTransaction02", false);
/*     */ 
/*     */       
/* 293 */       if (amount.doubleValue() > 0.0D && !reverse02) {
/* 294 */         String cleanImport = amount.newScale().toString().replaceAll("[.|,]", "");
/* 295 */         campoDe38 = campoDe38 + StringUtils.leftPad(cleanImport, 8, "0");
/*     */       } else {
/* 297 */         campoDe38 = campoDe38 + StringUtils.leftPad("", 8, "0");
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 302 */     campoDe38 = createAdditionalInfoGral2(campoDe38, ticket, vtolStoreMessage, context);
/* 303 */     return PackUtil.getPackedValue(StringUtils.rightPad(campoDe38, 76, "0"), 38, true);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateAbonoMonederoMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */