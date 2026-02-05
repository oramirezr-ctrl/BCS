/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardValeSuburbiaRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  30 */   private Logger logger = Logger.getLogger(getClass());
/*     */   
/*     */   protected String doIt(Context context) {
/*  33 */     (new ContextAssertions(context)).optional("storeOptions", StoreOptions.class)
/*  34 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  35 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*     */     
/*  37 */     this.logger.debug("validamos que la tarjeta ingresada es un vale");
/*     */     
/*  39 */     if (context.get("cardPaymentCardType") != null) {
/*  40 */       return null;
/*     */     }
/*     */     
/*  43 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  44 */     if (!Util.isSuburbiaTerminal(context, terminalDao)) {
/*  45 */       return null;
/*     */     }
/*     */ 
/*     */     
/*  49 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  51 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */ 
/*     */     
/*  54 */     String account = "";
/*  55 */     if (inputDto.getAccount() != null) {
/*  56 */       account = inputDto.getAccount();
/*     */     }
/*     */     
/*  59 */     String cardType = null;
/*  60 */     if (storeOptions.getBinesValeSuburbia() != null) {
/*  61 */       String[] binesValeSuburbiaArray = storeOptions.getBinesValeSuburbia().split(";");
/*  62 */       if (binesValeSuburbiaArray.length > 0 && account.length() >= 16) {
/*     */         
/*  64 */         String[] binValeSuburbiaArr = binesValeSuburbiaArray[0].split("=");
/*  65 */         String prefixSbbArray = binValeSuburbiaArr[0];
/*     */         
/*  67 */         String[] prefixSBB = prefixSbbArray.split(",");
/*     */         
/*  69 */         for (int i = 0; i < prefixSBB.length; i++) {
/*  70 */           String prefix = prefixSBB[i];
/*  71 */           String cuenta = StringUtils.right(account, 16);
/*     */           
/*  73 */           this.logger.debug("prefix: " + prefix);
/*  74 */           this.logger.debug("El vale inicia con el prefijo: " + cuenta.startsWith(prefix));
/*     */           
/*  76 */           if (cuenta.startsWith(prefix) && cuenta.length() == 16) {
/*  77 */             this.logger.debug("Si inicia con prefijo");
/*     */             
/*  79 */             OperatorSession session = (OperatorSession)context.get("session");
/*     */             
/*  81 */             Boolean consulting = Boolean.FALSE;
/*  82 */             if (context.get("consulting") != null)
/*     */             {
/*  84 */               consulting = (Boolean)context.get("consulting");
/*     */             }
/*  86 */             if (!consulting.booleanValue()) {
/*  87 */               TransactionSubtype subtype = null;
/*  88 */               if (session.getSerializedTransaction() == null) {
/*  89 */                 subtype = (TransactionSubtype)context.get("transactionSubtype");
/*     */               } else {
/*  91 */                 Transaction tx = session.getSerializedTransaction().getTransaction();
/*  92 */                 subtype = tx.getType();
/*     */               } 
/*     */               
/*  95 */               this.logger.debug("Subtype: " + subtype);
/*     */ 
/*     */               
/*  98 */               if (context.get("entryMethod") != null) {
/*  99 */                 EntryMethodData emd = (EntryMethodData)context.get("entryMethod");
/* 100 */                 this.logger.debug("Metodo de entrada correcto: " + ((!emd.equals(EntryMethodData.SCNR) && (subtype.equals(TransactionSubtype.SALE) || subtype.equals(TransactionSubtype.RETURN))) ? 1 : 0));
/* 101 */                 if (!emd.equals(EntryMethodData.SCNR) && subtype.equals(TransactionSubtype.SALE)) {
/* 102 */                   return null;
/*     */                 }
/*     */               } else {
/* 105 */                 this.logger.debug("No tiene el metodo de entrada que se uso para el Vale");
/* 106 */                 return null;
/*     */               } 
/*     */               
/* 109 */               validateMonederoSale(session, binValeSuburbiaArr[6]);
/*     */             } 
/* 111 */             inputDto.setLogo(binValeSuburbiaArr[1]);
/* 112 */             inputDto.setHasWallet(new Boolean(binValeSuburbiaArr[4]));
/* 113 */             inputDto.setHasFirstDayDiscount(new Boolean(binValeSuburbiaArr[5]));
/*     */             
/* 115 */             Integer tenderId = ConstantsLiverpoolModel.TenderConstants.VALE_SUBURBIA_TENDER;
/* 116 */             if (session.getSerializedOptions().getStoreOptions().getTenderById(tenderId) == null)
/*     */             {
/* 118 */               return null;
/*     */             }
/*     */             
/* 121 */             context.put("accountCardVale", cuenta);
/* 122 */             LiverpoolCardPrefix cardPrefix = new LiverpoolCardPrefix();
/* 123 */             cardPrefix.setCardLength(16);
/* 124 */             cardPrefix.setEnabled(Boolean.TRUE);
/* 125 */             cardPrefix.setType(1);
/* 126 */             cardPrefix.setConfigTenderStoreId(ConstantsLiverpoolModel.TenderConstants.VALE_SUBURBIA_TENDER);
/* 127 */             cardPrefix.setPrefix(prefix);
/* 128 */             cardPrefix.setPrefixLength(prefix.length());
/*     */             
/* 130 */             context.put("cardPrefix", cardPrefix);
/*     */             
/* 132 */             context.put("tenderLiverpool", ConstantsLiverpoolModel.TenderConstants.VALE_SUBURBIA_TENDER);
/*     */             
/* 134 */             cardType = "VALE_SUBURBIA";
/* 135 */             context.put("cardPaymentCardType", cardType);
/*     */             
/* 137 */             this.logger.debug("context.TENDER_LIVERPOOL: " + context.get("tenderLiverpool").toString());
/* 138 */             this.logger.debug("context.CARD_PAYMENT_CARD_TYPE: " + context.get("cardPaymentCardType").toString());
/*     */           } 
/*     */         } 
/*     */       } 
/*     */     } 
/*     */     
/* 144 */     return null;
/*     */   }
/*     */ 
/*     */   
/*     */   private void validateMonederoSale(OperatorSession session, String excludeTransactions) {
/* 149 */     TransactionSubtype subtype = null;
/* 150 */     if (session.getSerializedTransaction() != null) {
/* 151 */       TicketLiverpool tx = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/* 152 */       subtype = tx.getAdditionalSubType();
/*     */     } 
/*     */     
/* 155 */     if (subtype != null && (subtype.equals(TransactionSubtypeLiverpool.SALE_MONEDERO) || subtype
/* 156 */       .equals(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)))
/* 157 */       throw BcBusinessExceptionFactory.create(11545); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ValidateCardValeSuburbiaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */