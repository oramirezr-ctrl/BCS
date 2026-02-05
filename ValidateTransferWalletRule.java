/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.monedero;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.MonederoCorporativo;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateTransferWalletRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*     */   protected String doIt(Context context) {
/*  35 */     (new ContextAssertions(context)).optional("account", String.class)
/*  36 */       .optional("isAbonoPromo", Boolean.class)
/*  37 */       .optional("storeOptions", StoreLiverpoolOptions.class)
/*  38 */       .optional("transaction", TicketLiverpool.class);
/*     */     
/*  40 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  41 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)context.get("transaction");
/*  42 */     String account = context.getString("account");
/*  43 */     List binesMonederosCorp = storeOptions.getMonederosCorporativos();
/*     */     
/*  45 */     if (Util.isBinCorporateWallet(account, binesMonederosCorp, context, "corporateWallet")) {
/*  46 */       MonederoCorporativo monederoCorporativo = (MonederoCorporativo)context.get("corporateWallet");
/*  47 */       validateTransferPromo(context, monederoCorporativo);
/*  48 */       validateTransferDevolucion(monederoCorporativo, ticketLiverpool);
/*     */     } 
/*     */     
/*  51 */     validateTrasferWallet(account, ticketLiverpool, binesMonederosCorp, context);
/*     */     
/*  53 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateTransferPromo(Context context, MonederoCorporativo monederoCorporativo) {
/*  62 */     if (context.getBool("isAbonoPromo", false) && monederoCorporativo
/*  63 */       .getPromoActivo() != null && monederoCorporativo
/*  64 */       .getPromoActivo().equalsIgnoreCase("false")) {
/*  65 */       throw BcBusinessExceptionFactory.create(51438);
/*     */     }
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateTransferDevolucion(MonederoCorporativo monederoCorporativo, TicketLiverpool ticketLiverpool) {
/*  75 */     if (ticketLiverpool.getType().is(TransactionSubtypeLiverpool.RETURN) && monederoCorporativo
/*  76 */       .getDevolucionActiva() != null && monederoCorporativo
/*  77 */       .getDevolucionActiva().equalsIgnoreCase("false")) {
/*  78 */       throw BcBusinessExceptionFactory.create(51439);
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
/*     */   private void validateTrasferWallet(String account, TicketLiverpool ticketLiverpool, List binesMonederoCorp, Context context) {
/*  93 */     TransactionSubtype subtype = TransactionSubtypeLiverpool.CONSULTATION;
/*  94 */     MonederoCorporativo monederoCorporativoOrigen = null;
/*  95 */     MonederoCorporativo monederoCorporativoDestino = null;
/*  96 */     if (ticketLiverpool != null && ticketLiverpool.getAdditionalSubType() != null) {
/*  97 */       subtype = ticketLiverpool.getAdditionalSubType();
/*     */     }
/*     */ 
/*     */ 
/*     */     
/* 102 */     boolean isTraspaso = ((subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO) || subtype.is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) && ticketLiverpool != null && StringUtils.isNotEmpty(ticketLiverpool.getMonederoElectronicoEmision()));
/*     */     
/* 104 */     if (isTraspaso) {
/* 105 */       String accountDest = ticketLiverpool.getMonederoElectronicoEmision();
/*     */ 
/*     */       
/* 108 */       boolean isEWallet = false;
/* 109 */       boolean isDilisaLPC = false;
/* 110 */       if (context.get("cardDilisaLogo") != null) {
/* 111 */         isDilisaLPC = true;
/*     */       }
/*     */ 
/*     */       
/* 115 */       StoreLiverpoolOptions slo = (StoreLiverpoolOptions)context.get("storeOptions");
/* 116 */       if (slo.getAccountLengthWallet() == accountDest.length()) {
/* 117 */         accountDest = accountDest.substring(12, 25);
/* 118 */         isEWallet = true;
/*     */       } 
/* 120 */       if (Util.isBinCorporateWallet(account, binesMonederoCorp, context, "origenAccount")) {
/* 121 */         monederoCorporativoOrigen = (MonederoCorporativo)context.get("origenAccount");
/*     */       }
/* 123 */       if (Util.isBinCorporateWallet(accountDest, binesMonederoCorp, context, "destinationAccount")) {
/* 124 */         monederoCorporativoDestino = (MonederoCorporativo)context.get("destinationAccount");
/*     */       }
/* 126 */       if (monederoCorporativoOrigen != null) {
/* 127 */         if (monederoCorporativoOrigen.getTraspasoActivo() != null && monederoCorporativoOrigen
/* 128 */           .getTraspasoActivo().equalsIgnoreCase("false")) {
/* 129 */           throw BcBusinessExceptionFactory.create(51440);
/*     */         }
/*     */         
/* 132 */         if (!Util.isTransferAllowed(monederoCorporativoOrigen.getTraspasoSoloA(), accountDest)) {
/* 133 */           throw BcBusinessExceptionFactory.create(51441);
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 138 */       if (monederoCorporativoDestino != null) {
/* 139 */         if (monederoCorporativoDestino.getTraspasoActivo() != null && monederoCorporativoDestino
/* 140 */           .getTraspasoActivo().equalsIgnoreCase("false")) {
/* 141 */           throw BcBusinessExceptionFactory.create(51440);
/*     */         }
/*     */         
/* 144 */         if (!Util.isTransferAllowed(monederoCorporativoDestino.getTraspasoSoloDe(), account))
/* 145 */           if (isEWallet) {
/* 146 */             if (!isDilisaLPC) {
/* 147 */               throw BcBusinessExceptionFactory.create(51442);
/*     */             }
/*     */           } else {
/* 150 */             throw BcBusinessExceptionFactory.create(51442);
/*     */           }  
/*     */       } 
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\monedero\ValidateTransferWalletRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */