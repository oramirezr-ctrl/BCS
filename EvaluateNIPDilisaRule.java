/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.validaciones.dilisa;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.ConstantsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.exception.ReadCardPaymentRequiredException;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.Iterator;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class EvaluateNIPDilisaRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  29 */   private static final Logger logger = Logger.getLogger(EvaluateNIPDilisaRule.class);
/*     */ 
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  34 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */ 
/*     */     
/*  37 */     if (storeOptions == null || !storeOptions.isDilisaNip()) {
/*  38 */       return null;
/*     */     }
/*     */     
/*  41 */     if (context.get("pinBlock") != null && context.get("pinBlock").equals("")) {
/*  42 */       logger.debug("Pinblock vacio, al confirmar nip se genero error en Z1");
/*  43 */       throw BcBusinessExceptionFactory.create(11493);
/*     */     } 
/*     */     
/*  46 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */     
/*  48 */     if (inputType != null && (inputType.is(EntryMethodData.SCNR) || inputType.is(EntryMethodData.KYD))) {
/*  49 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  53 */     boolean validAccount = false;
/*     */     
/*  55 */     String cardType = (String)context.get("cardPaymentCardType");
/*     */     
/*  57 */     logger.debug("cardType: " + cardType);
/*     */     
/*     */     try {
/*  60 */       validateBankDescription(context, storeOptions, cardType);
/*  61 */     } catch (Exception e) {
/*  62 */       logger.error("Ocurrió un error al recuperar la descripción del banco.");
/*     */     } 
/*     */ 
/*     */     
/*  66 */     InputMessageLiverpoolDTO inputDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  68 */     if (inputDTO != null) {
/*  69 */       String account = inputDTO.getAccount();
/*  70 */       if (StringUtils.isNotEmpty(account)) {
/*  71 */         List binesDilisa = storeOptions.getBinesDilisaNip();
/*  72 */         List binesDilisaNipAux = new ArrayList();
/*  73 */         if (binesDilisa != null) {
/*  74 */           binesDilisaNipAux.addAll(binesDilisa);
/*     */         }
/*     */         
/*  77 */         List binesLpc = storeOptions.getBinesLpcNip();
/*     */         
/*  79 */         if (binesLpc != null && !binesLpc.isEmpty()) {
/*  80 */           Iterator itVisa = binesLpc.iterator();
/*  81 */           while (itVisa.hasNext()) {
/*  82 */             binesDilisaNipAux.add(itVisa.next());
/*     */           }
/*     */         } 
/*  85 */         if (binesDilisaNipAux.size() > 0) {
/*  86 */           validAccount = Util.validateBinesDilisaNip(inputDTO.getAccount(), binesDilisaNipAux);
/*     */         }
/*     */         
/*  89 */         if (!validAccount) {
/*  90 */           List binesSuburbia = storeOptions.getBinesDilisaNipSuburbia();
/*  91 */           List binesSuburbiaAux = new ArrayList();
/*  92 */           if (binesSuburbia != null) {
/*  93 */             binesSuburbiaAux.addAll(binesSuburbia);
/*     */           }
/*  95 */           List binesVisaSuburbia = storeOptions.getBinesVisaNipSuburbia();
/*     */           
/*  97 */           if (binesVisaSuburbia != null && !binesVisaSuburbia.isEmpty()) {
/*  98 */             Iterator itVisa = binesVisaSuburbia.iterator();
/*  99 */             while (itVisa.hasNext()) {
/* 100 */               binesSuburbiaAux.add(itVisa.next());
/*     */             }
/*     */           } 
/*     */ 
/*     */           
/* 105 */           if (binesSuburbiaAux.size() > 0) {
/* 106 */             Iterator itSuburbia = binesSuburbiaAux.iterator();
/* 107 */             while (itSuburbia.hasNext()) {
/* 108 */               String dilisaSuburbiaConf = itSuburbia.next();
/* 109 */               if (account.startsWith(dilisaSuburbiaConf)) {
/* 110 */                 logger.debug("Es una dilisa valida de suburbia ya que inicia con las configuradas...");
/* 111 */                 validAccount = true;
/*     */                 
/*     */                 break;
/*     */               } 
/*     */             } 
/*     */           } 
/*     */         } 
/* 118 */         if (validAccount) {
/* 119 */           if (inputDTO.getTrack1() == null && inputDTO.getTrack2() == null) {
/* 120 */             throw new ReadCardPaymentRequiredException(context);
/*     */           }
/*     */ 
/*     */ 
/*     */ 
/*     */           
/* 126 */           boolean isDilisaMonedero = (inputType.is(EntryMethodData.MSR) && context.getBool("isValidateAccountMonedero", false) && "dilisa".equals(cardType));
/* 127 */           if (!isDilisaMonedero) {
/*     */             
/* 129 */             String cvv2 = inputDTO.getCvv2();
/* 130 */             logger.debug("Cvv2:" + cvv2);
/* 131 */             if (StringUtils.isEmpty(cvv2)) {
/* 132 */               cvv2 = "000";
/*     */             }
/* 134 */             context.put("cardPaymentinputCvv", cvv2);
/*     */           } 
/* 136 */         } else if (cardType == null) {
/* 137 */           TransactionSubtype subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */           
/* 139 */           if (!subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO)) {
/* 140 */             throw BcBusinessExceptionFactory.create(11461);
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 145 */       boolean isContactless = (inputDTO != null && inputDTO.getInputMode() != null && inputDTO.getInputMode().equals(ConstantsLiverpool.PinpadConstant.CONTACTLESS));
/*     */       
/* 147 */       logger.debug("EvaliteDilisa isFirmaElectronica : " + inputDTO.isFirmaElectronica() + " EvaliteDilisa isAutografa : " + inputDTO
/* 148 */           .isAutografa() + " EvaliteDilisa isContactless : " + isContactless + " traemos PIN_BLOCK : " + context
/*     */           
/* 150 */           .get("pinBlock"));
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
/* 161 */       if (inputDTO.isFirmaElectronica() || context.get("pinBlock") != null || isContactless) {
/* 162 */         context.put("isRequestNip", Boolean.FALSE);
/*     */       } else {
/* 164 */         context.put("isRequestNip", Boolean.TRUE);
/*     */       } 
/*     */     } 
/*     */ 
/*     */     
/* 169 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateBankDescription(Context context, StoreLiverpoolOptions storeOptions, String cardType) {
/* 174 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*     */     
/* 176 */     String bankDescDilisa = "";
/*     */     
/* 178 */     String[] banksConfiguration = storeOptions.getBanksConfigurations().split(";");
/*     */     
/* 180 */     if (banksConfiguration.length > 0) {
/* 181 */       for (int i = 0; i < banksConfiguration.length; i++) {
/*     */         
/* 183 */         String[] bankConf = banksConfiguration[i].split("=");
/* 184 */         if (bankConf.length > 1) {
/* 185 */           Integer bankCode = new Integer(0);
/* 186 */           if (!StringUtils.isEmpty(bankConf[0]) && StringUtils.isNumeric(bankConf[0])) {
/* 187 */             bankCode = Integer.valueOf(bankConf[0]);
/*     */           }
/* 189 */           String bankDesc = bankConf[1];
/* 190 */           if (prefix != null && prefix.getBankLiverpool() != null && bankCode
/* 191 */             .intValue() == prefix.getBankLiverpool().getId()) {
/* 192 */             context.put("bankcode", bankCode);
/* 193 */             context.put("bank", bankDesc);
/*     */           } 
/* 195 */           if (storeOptions.getBankCodeDilisa() != null && bankCode == 
/* 196 */             Integer.valueOf(storeOptions.getBankCodeDilisa())) {
/* 197 */             bankDescDilisa = bankDesc;
/*     */           }
/*     */         } 
/*     */       } 
/*     */     }
/* 202 */     if (cardType != null && cardType.equalsIgnoreCase("dilisa")) {
/* 203 */       context.put("bankcode", storeOptions.getBankCodeDilisa());
/* 204 */       context.put("bank", bankDescDilisa);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\validaciones\dilisa\EvaluateNIPDilisaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */