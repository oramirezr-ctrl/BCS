/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.session.SerializedOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.comm.vtolStore.VtolStoreMessageSender;
/*     */ import com.synthesis.bridge.liverpool.bcore.comm.vtolStore.VtolStoreResponseHandler;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.TerminalLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.configuration.VtolStoreConfiguration;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.PackUtil;
/*     */ import com.synthesis.fwk.util.encode.Base64;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ import org.springframework.context.support.FileSystemXmlApplicationContext;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class VtolStoreHelper
/*     */   implements IVtolStoreHelper
/*     */ {
/*  27 */   private static final Logger logger = Logger.getLogger(VtolStoreHelper.class);
/*     */   
/*  29 */   private static VtolStoreHelper instance = null;
/*     */   
/*     */   private static boolean vtolStoreInitialized = false;
/*     */   
/*     */   private static VtolStoreMessageSender messageSender;
/*     */   
/*     */   private static VtolStoreResponseHandler responseHandler;
/*     */   
/*     */   public static synchronized VtolStoreHelper getCurrent() {
/*  38 */     if (instance == null) {
/*  39 */       instance = new VtolStoreHelper();
/*     */     }
/*  41 */     if (!vtolStoreInitialized)
/*  42 */       instance.initialize(); 
/*  43 */     return instance;
/*     */   }
/*     */ 
/*     */   
/*     */   private void initialize() {
/*  48 */     String bcConfigPath = System.getProperty("bcPath", "");
/*  49 */     String vtolStoreConf = "ac-comm-tcpip-tr-vtolStore.xml";
/*  50 */     if (System.getProperty("vtolStore.conf") != null) {
/*  51 */       vtolStoreConf = System.getProperty("vtolStore.conf");
/*     */     }
/*  53 */     String[] acLocations = { "file:" + bcConfigPath + vtolStoreConf };
/*  54 */     FileSystemXmlApplicationContext fileSystemXmlApplicationContext = new FileSystemXmlApplicationContext(acLocations);
/*     */     
/*  56 */     setMessageSender((VtolStoreMessageSender)fileSystemXmlApplicationContext.getBean("vtolStoreMessageSender"));
/*     */     
/*  58 */     setResponseHandler((VtolStoreResponseHandler)fileSystemXmlApplicationContext.getBean("vtolStoreResponseHandler"));
/*     */     
/*  60 */     vtolStoreInitialized = true;
/*     */   }
/*     */   
/*     */   public static void setMessageSender(VtolStoreMessageSender messageSender) {
/*  64 */     VtolStoreHelper.messageSender = messageSender;
/*     */   }
/*     */   
/*     */   public static VtolStoreMessageSender getMessageSender() {
/*  68 */     return messageSender;
/*     */   }
/*     */   
/*     */   public static void setResponseHandler(VtolStoreResponseHandler responseHandler) {
/*  72 */     VtolStoreHelper.responseHandler = responseHandler;
/*     */   }
/*     */   
/*     */   public boolean isVtolStoreInitialized() {
/*  76 */     return vtolStoreInitialized;
/*     */   }
/*     */   
/*     */   public static byte[] getResponse(Integer terminalNumber, Integer messageNumber) {
/*  80 */     return responseHandler.getResponse(terminalNumber, messageNumber);
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   public static byte[] getResponse(Integer terminalNumber, Integer messageNumber, TerminalLiverpoolOptions terminalOptions) {
/*  90 */     if (messageNumber.intValue() == 0) {
/*  91 */       messageNumber = terminalOptions.incrementMessageConsecutive();
/*     */     }
/*  93 */     return responseHandler.getResponse(terminalNumber, messageNumber);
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
/*     */   public static void sendMessage(byte[] message, VtolStoreConfiguration vtolStoreConfiguration, TerminalLiverpoolOptions terminalOptions, Context context, Integer terminalNumber, Integer consecutivo_mensaje, boolean hasStore) {
/* 105 */     int destPos = 6;
/* 106 */     if (hasStore) {
/* 107 */       destPos = 13;
/*     */     }
/* 109 */     logger.debug("sendMessage");
/*     */     
/* 111 */     saveVtolStoreMessage((OperatorSession)context.get("session"), message);
/* 112 */     logger.debug("antes-getMessageConsecutiveByte");
/* 113 */     byte[] vtolMessageNumber = getMessageConsecutiveByte(consecutivo_mensaje);
/*     */ 
/*     */ 
/*     */     
/* 117 */     System.arraycopy(vtolMessageNumber, 0, message, destPos, 2);
/* 118 */     logger.debug("despues-getMessageConsecutiveByte");
/* 119 */     sendMessage(message, vtolStoreConfiguration, context, terminalNumber, consecutivo_mensaje, hasStore);
/*     */   }
/*     */ 
/*     */   
/*     */   private static void sendMessage(byte[] message, VtolStoreConfiguration vtolStoreConfiguration, Context context, Integer terminalNumber, Integer messageNumber, boolean hasStore) {
/* 124 */     List hostNameList = new ArrayList();
/* 125 */     context.put("hostNameList", hostNameList);
/* 126 */     logger.debug("antes-messageSender");
/* 127 */     Object result = messageSender.sendMessage(message, vtolStoreConfiguration, hostNameList, hasStore);
/* 128 */     logger.debug("despues-messageSender");
/* 129 */     if (result != null && terminalNumber != null) {
/* 130 */       logger.debug("setResponse");
/* 131 */       responseHandler.setResponse(terminalNumber, messageNumber, (byte[])result);
/*     */     } 
/*     */   }
/*     */   
/*     */   public static byte[] getMessageConsecutiveByte(Integer messageNumber) {
/* 136 */     String mensajeConsecutivo = messageNumber.toString();
/* 137 */     mensajeConsecutivo = StringUtils.leftPad(mensajeConsecutivo, 4, "0");
/* 138 */     byte[] buffer = new byte[2];
/*     */     try {
/* 140 */       buffer = PackUtil.getPackedValue(mensajeConsecutivo, 2, true);
/* 141 */     } catch (Exception e) {
/* 142 */       logger.error("Error: " + e, e);
/*     */     } 
/* 144 */     return buffer;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private static void saveVtolStoreMessage(OperatorSession session, byte[] vtolStoreMessage) {
/* 154 */     if (session != null) {
/* 155 */       SerializedOptions so = session.getSerializedOptions();
/* 156 */       String messages = (String)so.get("vtolStoreMessages");
/* 157 */       if (messages == null) {
/* 158 */         messages = "";
/*     */       } else {
/* 160 */         messages = messages + ",";
/* 161 */       }  messages = messages + Base64.encodeBytes(vtolStoreMessage, 2);
/* 162 */       so.set("vtolStoreMessages", messages);
/*     */     } 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\vtolstore\helper\VtolStoreHelper.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */