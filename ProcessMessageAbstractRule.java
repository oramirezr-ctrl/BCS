/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.PinpadUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Pack;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.StringUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.io.ByteArrayOutputStream;
/*     */ import java.io.IOException;
/*     */ import java.io.UnsupportedEncodingException;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ public abstract class ProcessMessageAbstractRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  22 */   public static final Logger logger = Logger.getLogger(ProcessMessageAbstractRule.class);
/*     */   
/*     */   private static final int MESSAGE_LENGTH_EMV = 251;
/*     */   
/*     */   private static final int MESSAGE_LENGTH_AMEX = 81;
/*     */   
/*     */   private static final int MESSAGE_LENGTH_LPC = 247;
/*     */ 
/*     */   
/*     */   public String getAuthorizationCode(byte[] response) {
/*  32 */     byte[] subResponse = getResponseSubArray(response);
/*     */     
/*  34 */     boolean mensaje61 = (response[8] == 97);
/*  35 */     boolean mensaje56 = (response[8] == 86);
/*  36 */     if (mensaje61) {
/*  37 */       subResponse = getResponseSubArray(response, 31, 38);
/*  38 */     } else if (mensaje56) {
/*  39 */       subResponse = getResponseSubArray(response, 30, 38);
/*     */     } 
/*  41 */     byte[] responseValue = new byte[8];
/*  42 */     System.arraycopy(subResponse, 3, responseValue, 0, 8);
/*  43 */     return StringUtilsLiverpool.removeInvalidCharacter(new String(responseValue));
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static String getResponseValue(byte[] response) {
/*  53 */     if (response.length < 67) {
/*  54 */       return "";
/*     */     }
/*  56 */     byte[] responseValue = new byte[38];
/*  57 */     String result = "";
/*     */ 
/*     */     
/*  60 */     boolean mensaje56 = (response[8] == 86);
/*  61 */     boolean mensaje60 = (response[8] == 96);
/*  62 */     boolean mensaje61 = (response[8] == 97);
/*  63 */     boolean mensaje69 = (response[8] == 105);
/*     */     
/*  65 */     if (mensaje60) {
/*  66 */       logger.debug("Inside IsMensaje60");
/*  67 */       System.arraycopy(response, 31, responseValue, 0, 38);
/*     */       try {
/*  69 */         int responseCode = getResponseCode(response);
/*  70 */         logger.debug(":LS: responseCode: " + responseCode);
/*  71 */         if (responseCode == 1 || responseCode == 2 || responseCode == 4) {
/*     */           
/*  73 */           result = new String(responseValue, "Cp1047");
/*  74 */           logger.debug("Message to show in Error Screen: " + result);
/*     */         } else {
/*  76 */           result = new String(responseValue);
/*     */         } 
/*  78 */         logger.debug("PrintMessage en Mensaje 60:" + StringUtilsLiverpool.removeInvalidCharacter(result));
/*  79 */       } catch (UnsupportedEncodingException e) {
/*  80 */         logger.error("ERROR generando cadenaEbcdic e:" + e, e);
/*  81 */         result = new String(responseValue);
/*     */       } 
/*     */     } else {
/*  84 */       if (mensaje61) {
/*  85 */         System.arraycopy(response, 31, responseValue, 0, 38);
/*  86 */       } else if (mensaje69 || mensaje56) {
/*  87 */         System.arraycopy(response, 30, responseValue, 0, 38);
/*     */       } else {
/*  89 */         System.arraycopy(response, 29, responseValue, 0, 38);
/*     */       } 
/*  91 */       result = new String(responseValue);
/*     */     } 
/*  93 */     return StringUtilsLiverpool.removeInvalidCharacter(result);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static int getResponseCode(byte[] response) {
/* 103 */     byte[] responseValue = new byte[1];
/* 104 */     System.arraycopy(response, 9, responseValue, 0, 1);
/* 105 */     Pack pack = new Pack();
/* 106 */     pack.setStringValue(responseValue);
/* 107 */     return pack.getValue();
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
/*     */   public int getPackedResponseValue(byte[] response, int position, int length) {
/* 120 */     byte[] responseValue = new byte[length];
/* 121 */     System.arraycopy(response, position, responseValue, 0, length);
/* 122 */     Pack pack = new Pack();
/* 123 */     pack.setStringValue(responseValue);
/* 124 */     return pack.getValue();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static byte[] getResponseSubArray(byte[] response) {
/* 135 */     byte[] responseValue = new byte[38];
/* 136 */     if (response.length > 67)
/* 137 */       System.arraycopy(response, 29, responseValue, 0, 38); 
/* 138 */     return responseValue;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public byte[] getResponseSubArray(byte[] response, int position, int lenght) {
/* 149 */     byte[] responseValue = new byte[lenght];
/* 150 */     System.arraycopy(response, position, responseValue, 0, lenght);
/* 151 */     return responseValue;
/*     */   }
/*     */   
/*     */   public String getValue(byte[] response, int position, int length) {
/* 155 */     byte[] responseValue = new byte[length];
/* 156 */     System.arraycopy(response, position, responseValue, 0, length);
/* 157 */     return new String(responseValue);
/*     */   }
/*     */   
/*     */   public static String getStringPackedResponseValue(byte[] response, int position, int length) {
/* 161 */     byte[] responseValue = new byte[length];
/* 162 */     System.arraycopy(response, position, responseValue, 0, length);
/* 163 */     Pack pack = new Pack();
/* 164 */     pack.setStringValue(responseValue);
/* 165 */     return pack.getStringValue();
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static byte[] getNoResponseMessage() {
/* 174 */     ByteArrayOutputStream message = new ByteArrayOutputStream(10);
/*     */     
/* 176 */     byte[] nada = new byte[300];
/*     */     
/*     */     try {
/* 179 */       message.write(nada);
/* 180 */       byte[] messageb = message.toByteArray();
/* 181 */       byte[] code = PackUtil.getPackedValue(9, 1, true);
/* 182 */       System.arraycopy(code, 0, messageb, 9, 1);
/* 183 */       return messageb;
/* 184 */     } catch (IOException e) {
/* 185 */       logger.error("Error getNoResponseMessage: " + e, e);
/* 186 */     } catch (Exception e) {
/* 187 */       logger.error("Error getNoResponseMessage: " + e, e);
/*     */     } 
/* 189 */     return message.toByteArray();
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
/*     */   public static void messageErrorResponse(TicketLiverpool ticketLiverpool, byte[] response, String responseMessage, String account, Context context) {
/* 203 */     if (account == null) {
/* 204 */       account = "";
/*     */     }
/* 206 */     context.put("refusedResponse", response);
/*     */     
/* 208 */     Util.createMessageErrorForEJ(account, "", "", context, "refusedResponse");
/*     */   }
/*     */ 
/*     */   
/*     */   public static byte[] getPinpadTag(byte[] response, Integer bankCode, boolean isLpc) throws UnsupportedEncodingException {
/* 213 */     logger.debug("AllResponseB64:" + Base64.encodeBytes(response) + " bankCode:" + bankCode);
/*     */     
/* 215 */     byte[] emvTag = new byte[255];
/* 216 */     int offset = 251;
/*     */     
/* 218 */     if (isLpc) offset = 247;
/*     */     
/* 220 */     if (bankCode.intValue() == 4) {
/* 221 */       offset = 81;
/*     */     }
/* 223 */     int respOffset = response.length - offset;
/* 224 */     if (isLpc && respOffset > 0 && respOffset <= 255) {
/* 225 */       System.arraycopy(response, offset, emvTag, 0, respOffset);
/* 226 */     } else if (respOffset > 0 && respOffset < 255) {
/* 227 */       System.arraycopy(response, offset, emvTag, 0, respOffset);
/* 228 */     } else if (respOffset < 0) {
/* 229 */       System.arraycopy(response, 0, emvTag, 0, response.length);
/*     */     } else {
/* 231 */       System.arraycopy(response, offset, emvTag, 0, response.length);
/*     */     } 
/*     */     
/* 234 */     logger.debug("Hex AllResponse:" + PinpadUtil.getAscToHex(response));
/* 235 */     logger.debug("Hex emvTag:" + PinpadUtil.getAscToHex(emvTag));
/* 236 */     return emvTag;
/*     */   }
/*     */   
/*     */   public static String getAccountOriginalMED(byte[] response) {
/* 240 */     String referenciaACC = getStringPackedResponseValue(response, 14, 12);
/* 241 */     logger.debug("ProcessValeMonederoPaymentMessageRule-referenciaACC:" + referenciaACC);
/*     */     
/* 243 */     String accountOriginal = referenciaACC.substring(11);
/* 244 */     logger.debug("ProcessValeMonederoPaymentMessageRule-accountOriginal:" + accountOriginal);
/* 245 */     return accountOriginal;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\ProcessMessageAbstractRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */