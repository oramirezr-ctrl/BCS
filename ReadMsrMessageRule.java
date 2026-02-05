/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.entry;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.TrackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ReadMsrMessageRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  25 */   private static final Logger logger = Logger.getLogger(ReadMsrMessageRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  29 */     (new ContextAssertions(context)).optional("entryMethod", EntryMethodData.class);
/*     */     
/*  31 */     EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/*     */     
/*  33 */     if (inputType != null && inputType.is(EntryMethodData.MSR)) {
/*     */       
/*  35 */       InputMessageLiverpoolDTO msrDTO = new InputMessageLiverpoolDTO();
/*  36 */       msrDTO.setInputDescriptor("D");
/*     */       
/*     */       try {
/*  39 */         (new ContextAssertions(context)).mandatory("track1", String.class);
/*  40 */       } catch (Exception e) {
/*  41 */         OperatorSession session = (OperatorSession)context.get("session");
/*  42 */         if (session != null) {
/*  43 */           session.addFieldRequest(new FieldRequest("track1", "dataType"));
/*  44 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/*  46 */         List fieldRequests = new ArrayList();
/*  47 */         fieldRequests.add(new FieldRequest("track1", "dataType"));
/*  48 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */       } 
/*     */ 
/*     */       
/*  52 */       String track1 = (String)context.get("track1");
/*  53 */       String respTrack1 = "";
/*  54 */       byte[] track1Decode = Base64.decode(track1);
/*     */       
/*     */       try {
/*  57 */         if (track1Decode != null || track1Decode.length > 0) {
/*  58 */           respTrack1 = new String(track1Decode, "ISO-8859-1");
/*  59 */           track1Decode = (respTrack1 != null && !respTrack1.equals("")) ? respTrack1.getBytes("ISO-8859-1") : null;
/*     */         } 
/*  61 */       } catch (UnsupportedEncodingException e) {
/*  62 */         logger.error("Error decodificando track2: " + e, e);
/*  63 */         track1Decode = null;
/*     */       } 
/*     */       
/*  66 */       msrDTO.setTrack1(track1Decode);
/*     */       
/*     */       try {
/*  69 */         (new ContextAssertions(context)).mandatory("track2", String.class);
/*  70 */       } catch (Exception e) {
/*  71 */         OperatorSession session = (OperatorSession)context.get("session");
/*  72 */         if (session != null) {
/*  73 */           session.addFieldRequest(new FieldRequest("track2", "dataType"));
/*  74 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/*  76 */         List fieldRequests = new ArrayList();
/*  77 */         fieldRequests.add(new FieldRequest("track2", "dataType"));
/*  78 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */       } 
/*     */ 
/*     */       
/*  82 */       String track2 = (String)context.get("track2");
/*  83 */       String respTrack2 = "";
/*  84 */       byte[] track2Decode = Base64.decode(track2);
/*     */       
/*     */       try {
/*  87 */         if (track2Decode != null || track2Decode.length > 0) {
/*  88 */           respTrack2 = new String(Base64.decode(track2), "ISO-8859-1");
/*     */         }
/*     */         
/*  91 */         if (respTrack2.startsWith(";") && respTrack2.length() > 1) {
/*  92 */           respTrack2 = respTrack2.substring(1);
/*     */         }
/*     */         
/*  95 */         track2Decode = (respTrack2 != null && !respTrack2.equals("")) ? respTrack2.getBytes("ISO-8859-1") : null;
/*     */       }
/*  97 */       catch (UnsupportedEncodingException e) {
/*  98 */         logger.error("Error decodificando track2: " + e, e);
/*  99 */         track2Decode = null;
/*     */       } 
/*     */       
/* 102 */       boolean isValidateAccountEmployee = context.getBool("isValidateAccountEmployee", false);
/*     */ 
/*     */       
/* 105 */       String accountMsr = "";
/*     */       
/*     */       try {
/* 108 */         msrDTO.setTrack2(track2Decode);
/* 109 */         TrackUtil trackutil = new TrackUtil(respTrack1, respTrack2);
/* 110 */         msrDTO.setNombre(trackutil.getUser());
/* 111 */         if (trackutil != null && trackutil.getAccount() != null)
/*     */         {
/* 113 */           logger.debug("NAPSEMEX-4036 trackUtil.getAccount: " + FormatUtilsLiverpool.maskAccount(trackutil.getAccount()));
/*     */         }
/* 115 */         msrDTO.setAccount(trackutil.getAccount());
/* 116 */         accountMsr = trackutil.getAccount();
/* 117 */       } catch (Exception e) {
/* 118 */         logger.error("Track1Decode: " + track1);
/* 119 */         logger.error("Track2Decode: " + track2);
/* 120 */         logger.error("Track1: " + ((track1Decode != null) ? new String(track1Decode) : "Es nulo"));
/* 121 */         logger.error("Track2: " + ((track2Decode != null) ? new String(track2Decode) : "Es nulo"));
/* 122 */         msrDTO.setTrack2(null);
/* 123 */         logger.error("Error parseando tracks: " + e, e);
/*     */       } 
/*     */       
/* 126 */       context.put("account", accountMsr);
/*     */       
/* 128 */       if (!isValidateAccountEmployee) {
/*     */ 
/*     */         
/* 131 */         msrDTO.setCvv2(null);
/* 132 */         if (context.get("cardPaymentinputCvv") != null) {
/* 133 */           String inputCvv = (String)context.get("cardPaymentinputCvv");
/* 134 */           msrDTO.setCvv2(inputCvv);
/*     */         } 
/*     */       } 
/*     */       
/* 138 */       context.put("cardPaymentResponseDto", msrDTO);
/*     */     } 
/*     */     
/* 141 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\entry\ReadMsrMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */