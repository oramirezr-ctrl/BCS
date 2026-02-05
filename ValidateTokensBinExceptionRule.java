/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateTokensBinExceptionRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  27 */   private static final Logger logger = Logger.getLogger(ValidateTokensBinExceptionRule.class.getName());
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  31 */     (new ContextAssertions(context))
/*  32 */       .mandatory("storeOptions", StoreOptions.class)
/*  33 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  34 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  35 */       .optional("cardPaymentCardType", String.class)
/*  36 */       .optional("transaction", TicketLiverpool.class)
/*  37 */       .optional("session", OperatorSession.class);
/*     */ 
/*     */     
/*  40 */     InputMessageLiverpoolDTO pinpadDTO = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  41 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */ 
/*     */     
/*  44 */     if (inputType != null && inputType
/*  45 */       .is(EntryMethodData.PPAD) && pinpadDTO != null && pinpadDTO
/*     */       
/*  47 */       .getOrigResponse() != null && pinpadDTO
/*  48 */       .getRequestMessage().equals("C53")) {
/*     */       try {
/*  50 */         processTokensBinExcepcion9F6E(pinpadDTO.getOrigResponse(), pinpadDTO, context);
/*  51 */       } catch (UnsupportedEncodingException e) {
/*  52 */         logger.error("Error:" + e, e);
/*     */       } 
/*     */     }
/*     */     
/*  56 */     return null;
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
/*     */   private void processTokensBinExcepcion9F6E(String response, InputMessageLiverpoolDTO pinpadDTO, Context context) throws UnsupportedEncodingException {
/*  69 */     int offset = response.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  70 */     if (offset > 0) {
/*     */       
/*  72 */       String response2 = response.substring(offset + 1);
/*  73 */       offset = response2.indexOf(new String(new byte[] { -63 }, "ISO-8859-1"));
/*  74 */       if (offset > 0) {
/*     */         
/*     */         try {
/*  77 */           String emvTagE1 = PinpadUtil.getE1E2("E1", response);
/*     */ 
/*     */           
/*  80 */           String emvTagE2 = PinpadUtil.getE1E2("E2", response);
/*     */           
/*  82 */           StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  83 */           LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*  84 */           String cardType = (String)context.get("cardPaymentCardType");
/*     */           
/*  86 */           boolean isBinAmexRemove9F6e = storeOptions.isBinAmexRemove9F6e();
/*  87 */           boolean isAmex = (Util.getAdquiriente(prefix, cardType) == 3);
/*     */ 
/*     */           
/*  90 */           if (isAmex && isBinAmexRemove9F6e) {
/*  91 */             logger.debug("EST-1599 antes de remove9F6E() - emvTagE1" + emvTagE1);
/*  92 */             emvTagE1 = remove9F6E(emvTagE1, "E1");
/*  93 */             logger.debug("InputMessageFromPPAD - processTrack2BinExcepcion:: emvTagE1toHex: " + 
/*  94 */                 PinpadUtil.getAscToHex(emvTagE1.getBytes("ISO-8859-1")));
/*  95 */             logger.debug("EST-1599 antes de remove9F6E() - emvTagE2" + emvTagE2);
/*  96 */             emvTagE2 = remove9F6E(emvTagE2, "E2");
/*  97 */             logger.debug("InputMessageFromPPAD - processTrack2BinExcepcion:: emvTagE2toHex: " + 
/*  98 */                 PinpadUtil.getAscToHex(emvTagE2.getBytes("ISO-8859-1")));
/*     */           } 
/*     */ 
/*     */           
/* 102 */           if (emvTagE1 != null && emvTagE1.length() > 0 && emvTagE2 != null && emvTagE2.length() > 0) {
/*     */             
/* 104 */             emvTagE1 = PinpadUtil.hexToChar("E1") + PinpadUtil.hexToChar(Integer.toHexString(emvTagE1.length())) + emvTagE1;
/* 105 */             emvTagE2 = PinpadUtil.hexToChar("E2") + PinpadUtil.hexToChar(Integer.toHexString(emvTagE2.length())) + emvTagE2;
/*     */ 
/*     */             
/* 108 */             String emvTags = emvTagE2.concat(emvTagE1);
/* 109 */             logger.debug("InputMessageFromPPAD - processTrack2BinExcepcion:: emvTagE2toHex: " + 
/* 110 */                 PinpadUtil.getAscToHex(emvTagE2.getBytes("ISO-8859-1")));
/* 111 */             pinpadDTO.setTokensBinExcepcion(emvTags.getBytes("ISO-8859-1"));
/*     */           } 
/* 113 */         } catch (Exception e) {
/* 114 */           throw BcBusinessExceptionFactory.create(51072);
/*     */         } 
/*     */       }
/*     */     } 
/*     */   }
/*     */ 
/*     */   
/*     */   private String remove9F6E(String emvTag, String tag) {
/*     */     try {
/* 123 */       int offset = tlvPosicion(emvTag, new byte[] { -97, 110 });
/* 124 */       if (offset >= 0) {
/* 125 */         logger.debug("9F6E antes tag BinException" + tag + ": " + PinpadUtil.getAscToHex(emvTag.getBytes("ISO-8859-1")));
/*     */         
/* 127 */         emvTag = emvTag.substring(0, offset);
/* 128 */         logger.debug("9F6E despues tag BinException" + tag + ": " + PinpadUtil.getAscToHex(emvTag.getBytes("ISO-8859-1")));
/* 129 */         return emvTag;
/*     */       } 
/* 131 */     } catch (Exception e) {
/* 132 */       logger.error(e.getMessage());
/*     */     } 
/* 134 */     return emvTag;
/*     */   }
/*     */   
/*     */   private int tlvPosicion(String response, byte[] tlvBytes) {
/* 138 */     String stringData = PinpadUtil.getStringIso8859(tlvBytes);
/* 139 */     return response.indexOf(stringData);
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateTokensBinExceptionRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */