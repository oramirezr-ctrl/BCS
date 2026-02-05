/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.util.DecimalNumber;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.representations.EntryMethodLiverpoolData;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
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
/*     */ public class ValidateAccountWalletRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  38 */   private Logger logger = Logger.getLogger(ValidateAccountWalletRule.class);
/*     */ 
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  43 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  44 */     context.put("validateAccountWallet", Boolean.FALSE);
/*  45 */     if (!storeOptions.isElectronicWallet()) {
/*  46 */       return null;
/*     */     }
/*     */     
/*  49 */     if ((String)context.get("account") == null && context
/*  50 */       .getBoolean("itemHasWarranties", Boolean.FALSE).equals(Boolean.TRUE)) {
/*  51 */       return null;
/*     */     }
/*     */     
/*  54 */     inputAccout(context);
/*     */ 
/*     */     
/*  57 */     if (!validateAccount(context)) {
/*  58 */       return null;
/*     */     }
/*     */     
/*  61 */     validateEntryMethod(context);
/*     */ 
/*     */     
/*  64 */     validateTransaction(context);
/*     */ 
/*     */     
/*  67 */     validateTraspaso(context);
/*     */     
/*  69 */     context.put("validateAccountWallet", Boolean.TRUE);
/*  70 */     if (context.getBool("consulting", false)) {
/*  71 */       context.put("isEWallet", Boolean.TRUE);
/*     */     }
/*     */     
/*  74 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void inputAccout(Context context) {
/*     */     try {
/*  84 */       (new ContextAssertions(context)).mandatory("account", String.class);
/*  85 */     } catch (Exception e) {
/*  86 */       List fieldRequests = new ArrayList();
/*  87 */       List activeDevice = new ArrayList();
/*  88 */       FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("accountEWallet", "alphanumeric", "account", "labelAccountEWalletTitle");
/*     */ 
/*     */       
/*  91 */       fieldRequest.putAdditionalInformation("labelTitle", 
/*  92 */           Messages.get("label.required.labelCardAccountTitle"));
/*  93 */       activeDevice.add(EntryMethodData.SCNR.toString());
/*  94 */       fieldRequest.putAdditionalInformation("activeDevice", activeDevice);
/*  95 */       fieldRequests.add(fieldRequest);
/*  96 */       throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */     } 
/*     */ 
/*     */     
/* 100 */     if (StringUtils.isEmpty((String)context.get("account"))) {
/* 101 */       throw BcBusinessExceptionFactory.create(11418);
/*     */     }
/*     */   }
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
/*     */   private void validateTransaction(Context context) {
/* 117 */     String cardType = (String)context.get("cardPaymentCardType");
/* 118 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */     
/* 120 */     if (ticketLiverpool != null && ticketLiverpool.getType().is(TransactionSubtypeLiverpool.RETURN) && (
/* 121 */       ticketLiverpool.isEmployeeTransaction() || ticketLiverpool
/* 122 */       .getAdditionalSubType().is(TransactionSubtypeLiverpool.REFUND_AGENCIA_VIAJES)) && 
/* 123 */       !cardType.equals("dilisa")) {
/* 124 */       throw BcBusinessExceptionFactory.create(11424);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateTraspaso(Context context) {
/* 136 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*     */ 
/*     */     
/* 139 */     if (ticketLiverpool != null && !StringUtils.isEmpty(context.getString("idTokenEWallet"))) {
/* 140 */       TransactionSubtype subtype = ticketLiverpool.getAdditionalSubType();
/*     */ 
/*     */       
/* 143 */       boolean isTraspaso = ((subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO) || subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) && StringUtils.isNotEmpty(ticketLiverpool.getMonederoElectronicoEmision()));
/*     */       
/* 145 */       if (isTraspaso) {
/* 146 */         String accountEWallet = context.getString("account");
/* 147 */         if (ticketLiverpool.getMonederoElectronicoEmision().equals(accountEWallet) || 
/* 148 */           validateAccountEwallet(context)) {
/* 149 */           throw BcBusinessExceptionFactory.create(11360);
/*     */         }
/*     */       } 
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateEntryMethod(Context context) {
/* 164 */     EntryMethodData entryMethod = (EntryMethodData)context.get("entryMethod");
/*     */     
/* 166 */     if (entryMethod.is(EntryMethodLiverpoolData.KYD) && !context.getBool("consulting", false)) {
/* 167 */       if (!Util.isStoreKeyedEWallet(context)) {
/* 168 */         throw BcBusinessExceptionFactory.create(11418);
/*     */       }
/* 170 */     } else if (!entryMethod.is(EntryMethodLiverpoolData.SCNR)) {
/* 171 */       throw BcBusinessExceptionFactory.create(11418);
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateAccount(Context context) {
/* 183 */     StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 184 */     String accountEWallet = (String)context.get("account");
/* 185 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 186 */     this.logger.debug("accountEWallet:" + accountEWallet);
/* 187 */     boolean isValidat = false;
/*     */     
/* 189 */     if (accountEWallet.length() == slo.getAccountLengthWallet() || accountEWallet.length() == slo.getAccountLengthCard()) {
/*     */       
/* 191 */       boolean isAbonoPromo = context.getBool("isAbonoPromo");
/*     */       
/* 193 */       boolean isEscaneada = ((EntryMethodData)context.get("entryMethod") != null && ((EntryMethodData)context.get("entryMethod")).equals(EntryMethodData.SCNR));
/*     */ 
/*     */       
/* 196 */       if (isAbonoPromo && accountEWallet.length() == slo.getAccountLengthCard()) return false; 
/* 197 */       if (isAbonoPromo && !isEscaneada) return false;
/*     */       
/* 199 */       Boolean validateMonedero = context.getBoolean("validateLpcMonedero", Boolean.FALSE);
/* 200 */       if (ticketLiverpool != null && ticketLiverpool.isRefundPocket() && validateMonedero.booleanValue() && accountEWallet.length() != slo.getAccountLengthWallet()) {
/* 201 */         return false;
/*     */       }
/*     */       
/* 204 */       if (Util.validatePrefixMonederoTokenizado(context, (String)context.get("account"), "8")) {
/*     */         
/* 206 */         context.put("cardPaymentCardType", "monedero");
/* 207 */         isValidat = true;
/* 208 */       } else if (Util.validateTarjetaTokenizada(context)) {
/* 209 */         validateAmount(context);
/* 210 */         context.put("cardPaymentCardType", "dilisa");
/* 211 */         isValidat = true;
/* 212 */       } else if (isEscaneada && Util.validateMonederoVirtual(slo, context.getString("account"), "8")) {
/*     */         
/* 214 */         if (slo.getAccountLengthWallet() == accountEWallet.length()) {
/* 215 */           this.logger.debug("TP-150 Account EWallet scanned: " + accountEWallet);
/* 216 */           context.put("account", accountEWallet.substring(12, 25));
/*     */         } 
/*     */         
/* 219 */         context.put("cardPaymentCardType", "monedero");
/* 220 */         isValidat = true;
/*     */       } 
/*     */     } 
/*     */     
/* 224 */     if (isValidat) {
/* 225 */       context.put("accountEWallet", accountEWallet);
/*     */     }
/* 227 */     return isValidat;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateAmount(Context context) {
/* 237 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 238 */     if (ticket != null && 
/* 239 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_VW) && 
/* 240 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_INSTITUTIONAL) && 
/* 241 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) && 
/* 242 */       !ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) {
/* 243 */       DecimalNumber paymentAmount = (DecimalNumber)context.get("paymentAmount");
/* 244 */       if (paymentAmount == null) {
/* 245 */         context.put("paymentAmount", ticket.getTotalBalance());
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private boolean validateAccountEwallet(Context context) {
/* 259 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/* 260 */     String accountEmision = Util.getMonederoTokenizado(context, ticketLiverpool.getMonederoElectronicoEmision(), "8");
/*     */     
/* 262 */     String accountPay = Util.getMonederoTokenizado(context, (String)context.get("account"), "8");
/*     */ 
/*     */     
/* 265 */     if (accountEmision != null && accountPay != null && accountEmision.equals(accountPay)) {
/* 266 */       return true;
/*     */     }
/* 268 */     return false;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\ValidateAccountWalletRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */