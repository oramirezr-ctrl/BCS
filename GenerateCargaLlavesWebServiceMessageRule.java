/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm.impl;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.IStoreDAO;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper.WarningHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IMacAddressDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.helper.eic.helper.EicHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import com.synthesis.fwk.retailmodel.impl.Store;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class GenerateCargaLlavesWebServiceMessageRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  24 */   private static final Logger logger = Logger.getLogger(GenerateCargaLlavesWebServiceMessageRule.class.getName());
/*     */ 
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  29 */     String request = generaCargaLlave(context);
/*     */     
/*  31 */     byte[] response = (byte[])sendEICMessage(request, context, "warning.aviso.peticion.carga.llave.maestra", -1);
/*     */     
/*  33 */     context.put("eicResponseMessage", response);
/*     */     
/*  35 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */   
/*     */   String generaCargaLlave(Context context) {
/*  41 */     boolean isCargaLlaveSesion = context.getBool("isLoadingSessionKeys");
/*  42 */     logger.debug("isCargaLlaveSesion: " + isCargaLlaveSesion);
/*  43 */     String requestTemplate = Messages.get(isCargaLlaveSesion ? "EIC_REQUEST_CARGA_LLAVE_DE_SESSION" : "EIC_REQUEST_CARGA_LLAVE_MAESTRA");
/*  44 */     logger.debug("requestTemplate: " + requestTemplate);
/*  45 */     IMacAddressDAO macAddressDAO = (IMacAddressDAO)DaoFactory.create(IMacAddressDAO.class);
/*     */     
/*  47 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  49 */     String llaveAleatoria = "";
/*  50 */     String storePinpad = "";
/*  51 */     String nombrePinpad = "";
/*  52 */     String versionPinpad = "";
/*  53 */     String serialPinpad = "";
/*     */     
/*  55 */     if (!isCargaLlaveSesion && inputDto != null) {
/*  56 */       llaveAleatoria = inputDto.getLlaveAleatoriaRSA();
/*  57 */       storePinpad = inputDto.getStorePinpad();
/*  58 */       nombrePinpad = inputDto.getNombrePinpad();
/*  59 */       versionPinpad = inputDto.getVersionPinpad();
/*  60 */       serialPinpad = inputDto.getSerialPinpad();
/*     */     } 
/*     */     
/*  63 */     logger.debug("Llave aleatoria: " + llaveAleatoria);
/*  64 */     logger.debug("storePinpad: " + storePinpad);
/*  65 */     logger.debug("nombrePinpad: " + nombrePinpad);
/*  66 */     logger.debug("versionPinpad: " + versionPinpad);
/*  67 */     logger.debug("serialPinpad: " + serialPinpad);
/*     */     
/*  69 */     String macAddress = Util.getMacAddress(context, macAddressDAO);
/*  70 */     IStoreDAO storeDao = (IStoreDAO)DaoFactory.create(IStoreDAO.class);
/*  71 */     String storeCode = context.getString("storeCode");
/*  72 */     Store store = storeDao.getStoreByCode(storeCode);
/*     */     
/*  74 */     String terminalCode = StringUtils.leftPad(context.get("terminalCode").toString(), 4, "0");
/*  75 */     logger.debug("terminalCode a 3 digitos : " + terminalCode);
/*  76 */     String storeCode3Digitos = "";
/*  77 */     if (storeCode.length() >= 4) {
/*  78 */       storeCode3Digitos = "L" + storeCode.substring(storeCode.length() - 3, storeCode.length());
/*     */     } else {
/*  80 */       storeCode3Digitos = "L" + StringUtils.leftPad(storeCode, 3, "0");
/*     */     } 
/*  82 */     logger.debug("storeCode3Digitos : " + storeCode3Digitos);
/*     */     
/*  84 */     requestTemplate = StringUtils.replace(requestTemplate, "${transactionId}", "0001");
/*  85 */     requestTemplate = StringUtils.replace(requestTemplate, "${macAddress}", macAddress);
/*  86 */     requestTemplate = StringUtils.replace(requestTemplate, "${nombreEcr}", terminalCode);
/*  87 */     requestTemplate = StringUtils.replace(requestTemplate, "${nombrePc}", terminalCode);
/*  88 */     requestTemplate = StringUtils.replace(requestTemplate, "${nombreSucursal}", storeCode3Digitos);
/*  89 */     requestTemplate = StringUtils.replace(requestTemplate, "${numeroSerieTerminal}", serialPinpad);
/*  90 */     if (!isCargaLlaveSesion) {
/*  91 */       requestTemplate = StringUtils.replace(requestTemplate, "${llave}", llaveAleatoria);
/*     */     }
/*     */     
/*  94 */     return requestTemplate;
/*     */   }
/*     */   
/*     */   private Object sendEICMessage(String request, Context context, String waitingMessage, int errorCode) {
/*  98 */     logger.debug("request ws carga llaves : " + request);
/*  99 */     Object response = null;
/*     */     try {
/* 101 */       WarningHelper.showWarning(Messages.get(waitingMessage));
/* 102 */       response = EicHelper.send(request.getBytes());
/*     */ 
/*     */       
/* 105 */       logger.debug("response ws carga llaves : " + response.toString());
/* 106 */     } catch (Exception e) {
/*     */       
/* 108 */       if (errorCode == -1) {
/* 109 */         throw BcBusinessExceptionFactory.create(51101);
/*     */       }
/* 111 */       throw BcBusinessExceptionFactory.create(errorCode);
/*     */     } finally {
/*     */       
/* 114 */       WarningHelper.closeWarning();
/*     */     } 
/* 116 */     return response;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\impl\GenerateCargaLlavesWebServiceMessageRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */