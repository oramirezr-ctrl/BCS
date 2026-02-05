/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.Transaction;
/*     */ import com.synthesis.bridge.bcore.i18n.Messages;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.CustomerCdpResponse;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ShowUniqueCustomerRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  27 */   private static final Logger logger = Logger.getLogger(ShowUniqueCustomerRule.class);
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  31 */     OperatorSession session = (OperatorSession)context.get("session");
/*  32 */     Transaction tx = session.getSerializedTransaction().getTransaction();
/*  33 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  35 */     if (tx == null) {
/*  36 */       logger.debug("Error - No existe transacción.");
/*  37 */       return null;
/*     */     } 
/*     */     
/*  40 */     TicketLiverpool ticketLiverpool = (TicketLiverpool)tx;
/*     */     
/*  42 */     CustomerCdpResponse customerCdpResponse = ticketLiverpool.getCustomerCdpResponse();
/*     */     
/*  44 */     if (customerCdpResponse == null) {
/*  45 */       return null;
/*     */     }
/*     */     
/*  48 */     String mail = "";
/*  49 */     if (customerCdpResponse != null) {
/*  50 */       if (StringUtils.isNotEmpty(customerCdpResponse.getCorreoElectronico())) {
/*  51 */         mail = customerCdpResponse.getCorreoElectronico();
/*     */       }
/*  53 */       else if (context.get("customerCurrentMail") != null) {
/*  54 */         mail = context.getString("customerCurrentMail");
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/*     */     try {
/*  60 */       (new ContextAssertions(context)).mandatory("customerNewMail", String.class);
/*  61 */     } catch (Exception e) {
/*     */ 
/*     */       
/*  64 */       if (!storeOptions.isDisableCDP2() && 
/*  65 */         context.get("customerCurrentMail") != null) {
/*  66 */         String currentEmail = (String)context.get("customerCurrentMail");
/*  67 */         context.put("customerNewMail", currentEmail);
/*  68 */         if (!StringUtils.isEmpty(currentEmail)) {
/*  69 */           customerCdpResponse.setCorreoElectronico(currentEmail);
/*  70 */           customerCdpResponse.setMailInvalido(false);
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/*  75 */       logger.debug("Mail: " + mail);
/*     */       
/*  77 */       if (StringUtils.isEmpty(mail) || !Util.validateMailIncluyente(mail)) {
/*  78 */         customerCdpResponse.setMailInvalido(true);
/*     */       }
/*     */       
/*  81 */       if (customerCdpResponse.isMailInvalido()) {
/*  82 */         FieldLiverpoolRequest fieldLiverpoolRequest1 = new FieldLiverpoolRequest("customerNewMail", "alphanumeric", mail);
/*     */         
/*  84 */         fieldLiverpoolRequest1.putAdditionalInformation("labelTitle", 
/*  85 */             Messages.get("label.required.actualizarDatos"));
/*     */         
/*  87 */         fieldLiverpoolRequest1.putAdditionalInformation("titleAdditional", Messages.get("label.required.invalidMail") + " " + ((mail != null) ? mail : ""));
/*     */         
/*  89 */         fieldLiverpoolRequest1.putAdditionalInformation("updateCustomerMail", "updateCustomerMail");
/*     */ 
/*     */         
/*  92 */         session.addFieldRequest((FieldRequest)fieldLiverpoolRequest1);
/*  93 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*     */       
/*  96 */       FieldLiverpoolRequest fieldLiverpoolRequest = new FieldLiverpoolRequest("customerNewMail", "alphanumeric", mail);
/*     */       
/*  98 */       fieldLiverpoolRequest.putAdditionalInformation("labelTitle", 
/*  99 */           Messages.get("label.required.registroEncontrado"));
/*     */       
/* 101 */       fieldLiverpoolRequest.putAdditionalInformation("titleAdditional", 
/* 102 */           Messages.get("label.required.envioTicket"));
/*     */ 
/*     */       
/* 105 */       fieldLiverpoolRequest.putAdditionalInformation("additionalButtons", "buttonEdit");
/*     */       
/* 107 */       if (ticketLiverpool.hasGravityCustomer()) {
/* 108 */         fieldLiverpoolRequest.putAdditionalInformation("isGravtyCustomer", Boolean.TRUE);
/*     */       }
/*     */       
/* 111 */       session.addFieldRequest((FieldRequest)fieldLiverpoolRequest);
/* 112 */       throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */     } 
/*     */     
/* 115 */     String mailIngresado = (String)context.get("customerNewMail");
/*     */     
/* 117 */     logger.debug("MailIngresado: " + mailIngresado);
/*     */     
/* 119 */     if (ticketLiverpool.getCustomerCdpResponse().isMailInvalido() && ((
/* 120 */       StringUtils.isNotEmpty(mailIngresado) && !Util.validateMailIncluyente(mailIngresado)) || (mail != null && mail
/* 121 */       .length() == 0 && mailIngresado.length() == 0) || (mail != null && mail
/* 122 */       .equalsIgnoreCase(mailIngresado)))) {
/* 123 */       BcException ex = BcBusinessExceptionFactory.create(11479);
/* 124 */       ex.setContextString("customerNewMail");
/* 125 */       throw ex;
/* 126 */     }  if (mailIngresado != null && Util.validateMailIncluyente(mailIngresado)) {
/* 127 */       ticketLiverpool.getCustomerCdpResponse().setCorreoElectronico(mailIngresado);
/* 128 */       ticketLiverpool.getCustomerCdpResponse().setMailInvalido(false);
/* 129 */       session.getSerializedTransaction().setTransaction((Transaction)ticketLiverpool);
/*     */     } 
/*     */     
/* 132 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ShowUniqueCustomerRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */