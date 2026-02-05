/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.comm;
/*     */ 
/*     */ import ar.com.retailsolutions.common.util.Base64;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper.SimulateResponseMessageHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper.VtolStoreHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.rules.vtolstore.helper.WarningHelper;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.TerminalLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.configuration.VtolStoreConfiguration;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.Warning;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class SendMessageVtolStoreRule
/*     */   extends BusinessAbstractRule
/*     */   implements Rule
/*     */ {
/*  35 */   static final Logger logger = Logger.getLogger(SendMessageVtolStoreRule.class);
/*     */   static Class array$B;
/*     */   
/*     */   protected String doIt(Context context) {
/*  39 */     (new ContextAssertions(context)).optional("vtolStoreResponseRequired", Boolean.class)
/*  40 */       .optional("transaction", TicketLiverpool.class)
/*  41 */       .mandatory("vtolStoreMessageNumber", Integer.class)
/*  42 */       .mandatory("vtolStoreMessage", (array$B == null) ? (array$B = class$("[B")) : array$B)
/*  43 */       .optional("terminalCode", String.class)
/*  44 */       .optional("terminal", TerminalLiverpool.class)
/*  45 */       .optional("terminalOptions", TerminalLiverpoolOptions.class)
/*  46 */       .optional("session", OperatorSession.class);
/*     */ 
/*     */     
/*  49 */     byte[] response = null;
/*  50 */     byte[] message = (byte[])context.get("vtolStoreMessage");
/*     */     
/*  52 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*  53 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/*  55 */     Integer terminalNumber = new Integer(0);
/*  56 */     if (context.get("terminalCode") != null) {
/*  57 */       terminalNumber = Integer.valueOf(context.get("terminalCode").toString());
/*  58 */     } else if (ticket != null) {
/*  59 */       terminalNumber = Integer.valueOf(ticket.getTerminalCode());
/*     */     } 
/*     */ 
/*     */     
/*  63 */     if (isResponseSimulated(context)) {
/*  64 */       if (ticket != null && ticket.getTransactionID() != null) {
/*  65 */         response = SimulateResponseMessageHelper.getInstance().getResponse(message, terminalNumber, ticket
/*  66 */             .getTransactionID().getTransactionNumber());
/*  67 */         context.put("vtolStoreResponse", response);
/*     */       } 
/*     */       
/*  70 */       if (response == null) {
/*  71 */         throw BcBusinessExceptionFactory.create(11451);
/*     */       }
/*  73 */       return null;
/*     */     } 
/*     */     
/*  76 */     Boolean responseRequired = Boolean.TRUE;
/*  77 */     if (context.get("vtolStoreResponseRequired") != null) {
/*  78 */       responseRequired = (Boolean)context.get("vtolStoreResponseRequired");
/*     */     }
/*     */     
/*  81 */     TerminalLiverpoolOptions terminalOptions = (TerminalLiverpoolOptions)context.get("terminalOptions");
/*     */     
/*  83 */     Integer messageNumber = terminalOptions.incrementMessageConsecutive();
/*     */     
/*  85 */     boolean isReintentoConfirmacionCodi = context.getBool("isReintentoConfirmacionCodi", false);
/*     */ 
/*     */ 
/*     */     
/*     */     try {
/*  90 */       if (!isReintentoConfirmacionCodi) {
/*  91 */         WarningHelper.showWarning(Messages.get("warning.aviso.vtolStore"));
/*     */       }
/*  93 */       VtolStoreHelper.getResponse(terminalNumber, messageNumber, terminalOptions);
/*  94 */       TerminalLiverpool terminal = (TerminalLiverpool)context.get("terminal");
/*  95 */       if (terminal == null) {
/*  96 */         String storeCode = context.getString("storeCode");
/*  97 */         if (storeCode != null) {
/*  98 */           ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  99 */           terminal = (TerminalLiverpool)terminalDao.findByTerminalCodeAndStoreCode(terminalNumber.toString(), storeCode);
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 104 */       VtolStoreConfiguration vtolStoreConfiguration = Util.getVtolStoreConfiguration(terminalOptions, terminal, terminalNumber
/* 105 */           .toString());
/*     */       
/* 107 */       boolean hasStore = context.getBool("vtolMessageHasStore", false);
/*     */ 
/*     */       
/* 110 */       logger.debug("mensaje a B24:" + Base64.encodeBytes(message));
/* 111 */       VtolStoreHelper.getCurrent(); VtolStoreHelper.sendMessage(message, vtolStoreConfiguration, terminalOptions, context, terminalNumber, messageNumber, hasStore);
/*     */ 
/*     */       
/* 114 */       long timeout = vtolStoreConfiguration.getBackValidationTO();
/*     */       
/* 116 */       int time = 0;
/*     */       do {
/* 118 */         response = VtolStoreHelper.getResponse(terminalNumber, messageNumber);
/* 119 */         logger.debug("response B24:" + Base64.encodeBytes(response));
/* 120 */         if (response != null) {
/*     */           
/* 122 */           if (response.length > 67) {
/* 123 */             if (response.length > 69) {
/* 124 */               byte[] responseValue = new byte[response.length - 2];
/* 125 */               System.arraycopy(response, 0, responseValue, 0, 67);
/* 126 */               System.arraycopy(response, 69, responseValue, 67, responseValue.length - 67);
/* 127 */               response = responseValue;
/*     */             }
/*     */             else {
/*     */               
/* 131 */               byte[] responseValue = new byte[67];
/* 132 */               System.arraycopy(response, 0, responseValue, 0, 67);
/* 133 */               response = responseValue;
/*     */             } 
/*     */           }
/*     */         } else {
/*     */           try {
/* 138 */             Thread.sleep(500L);
/* 139 */             time += 500;
/* 140 */           } catch (Exception e) {
/* 141 */             throw BcBusinessExceptionFactory.create(11114);
/*     */           } 
/*     */         } 
/* 144 */       } while (time <= timeout && response == null);
/*     */ 
/*     */       
/* 147 */       if (time > timeout)
/*     */       {
/* 149 */         if (ticket != null)
/*     */         {
/*     */           
/* 152 */           createMessage(message, context, "TO");
/*     */         }
/*     */       }
/*     */       
/* 156 */       if (response == null) {
/*     */         
/* 158 */         if (responseRequired.booleanValue())
/* 159 */           throw BcBusinessExceptionFactory.create(11115); 
/* 160 */         if (ticket != null) {
/* 161 */           ticket.addMessageError(createMessage(message, context, "RD"));
/*     */         }
/*     */       } 
/*     */ 
/*     */       
/* 166 */       context.put("vtolStoreResponse", response);
/*     */     }
/* 168 */     catch (BcBusinessException e) {
/* 169 */       if (ticket != null) {
/* 170 */         List warningList = new ArrayList();
/* 171 */         Warning warning = new Warning();
/* 172 */         warning.setMessage(Messages.get("error.CICS_DIDNT_RECEIVE_MESSAGE"));
/* 173 */         warningList.add(warning);
/* 174 */         context.put("warningList", warningList);
/* 175 */         ticket.addMessageError(createMessage(message, context, "RD"));
/*     */       } 
/* 177 */       throw e;
/* 178 */     } catch (Exception e) {
/* 179 */       logger.error("SendMessage error:  ", e);
/* 180 */       throw BcBusinessExceptionFactory.create(51209);
/*     */     } finally {
/* 182 */       if (!isReintentoConfirmacionCodi) {
/* 183 */         WarningHelper.closeWarning();
/*     */       }
/*     */     } 
/* 186 */     return null;
/*     */   }
/*     */   
/*     */   private boolean isResponseSimulated(Context context) {
/* 190 */     return (System.getProperty("appEnvType", "null").equals("test") || 
/* 191 */       isTrainingMode(context) || 
/* 192 */       enabledEmbeddedMocks());
/*     */   }
/*     */   
/*     */   private boolean enabledEmbeddedMocks() {
/* 196 */     return (getBooleanFromConfig("embedded.services.enabled", false) && 
/* 197 */       getBooleanFromConfig("embedded.message.vtol", false));
/*     */   }
/*     */   private boolean getBooleanFromConfig(String key, boolean defaultValue) {
/* 200 */     String value = Messages.get(key);
/*     */     
/* 202 */     if (value == null || value.length() == 0 || key.equals(value)) {
/* 203 */       return defaultValue;
/*     */     }
/*     */     
/* 206 */     return Boolean.valueOf(value).booleanValue();
/*     */   }
/*     */   
/*     */   private boolean isTrainingMode(Context context) {
/* 210 */     TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/* 211 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 213 */     return ((ticket != null && ticket.isTrainingModeFlag()) || (session != null && session.isTrainingMode()));
/*     */   }
/*     */   
/*     */   private List createMessage(byte[] message, Context context, String type) {
/* 217 */     context.put("vtolTimeout", message);
/* 218 */     return Util.prepareMessageErrorForEJ("", "", type, context, "vtolTimeout");
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\comm\SendMessageVtolStoreRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */