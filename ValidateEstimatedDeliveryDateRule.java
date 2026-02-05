/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateEstimatedDeliveryDateRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  26 */   private static final Logger logger = Logger.getLogger(ValidateEstimatedDeliveryDateRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*     */     TicketLiverpool ticket;
/*  30 */     OperatorSession session = (OperatorSession)context.get("session");
/*  31 */     if (session.getSerializedTransaction() != null) {
/*  32 */       ticket = (TicketLiverpool)session.getSerializedTransaction().getTransaction();
/*     */     } else {
/*  34 */       ticket = (TicketLiverpool)context.get("transaction");
/*     */     } 
/*     */     
/*  37 */     if (ticket == null) {
/*  38 */       return null;
/*     */     }
/*  40 */     boolean isclickAndCollect = (ticket.getOptionSelectedOmnicanal() != null && ticket.getOptionSelectedOmnicanal().equals(ConstantsLiverpoolModel.TypesOmnicanal.CLICK_COLLECT));
/*     */     
/*  42 */     Boolean noProcessFechaEstimadaEntrega = Boolean.FALSE;
/*  43 */     if (context.get("noProcessFechaEstimadaEntrega") != null)
/*     */     {
/*  45 */       noProcessFechaEstimadaEntrega = (Boolean)context.get("noProcessFechaEstimadaEntrega");
/*     */     }
/*  47 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  48 */     boolean isMobileTerminal = Util.isMobileTerminal(context, terminalDao);
/*  49 */     boolean isterminalWeb = Util.isWebTerminal(context, terminalDao);
/*     */     
/*  51 */     if (ticket.isTrxOms() && !isclickAndCollect && !noProcessFechaEstimadaEntrega.booleanValue() && !isMobileTerminal && !isterminalWeb)
/*     */     {
/*  53 */       createPostalCodeFieldRequired(session, context, ticket);
/*     */     }
/*  55 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void createPostalCodeFieldRequired(OperatorSession session, Context context, TicketLiverpool ticket) {
/*  66 */     String codigoPostal = (context.get("codigoPostal") != null) ? (String)context.get("codigoPostal") : null;
/*     */ 
/*     */     
/*     */     try {
/*  70 */       if (codigoPostal == null) {
/*  71 */         logger.debug("--- Postal Code Invalid ---");
/*  72 */         (new ContextAssertions(context)).mandatory("codigoPostal", String.class);
/*     */       } else {
/*  74 */         validatePostalCode(codigoPostal);
/*  75 */         ticket.set("codigoPostal", codigoPostal);
/*     */       }
/*     */     
/*  78 */     } catch (BcBusinessException e) {
/*  79 */       if (codigoPostal == null) {
/*  80 */         FieldLiverpoolRequest _fieldRequest = new FieldLiverpoolRequest("codigoPostal", "alphanumeric", "", "labelTitleCP");
/*     */ 
/*     */         
/*  83 */         session.addFieldRequest((FieldRequest)_fieldRequest);
/*  84 */         throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */       } 
/*  86 */       throw e;
/*     */     } 
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private String validatePostalCode(String codigoPostal) {
/*  96 */     logger.debug("--- Validating Postal Code ---");
/*  97 */     if (!Util.isValidZipCode(codigoPostal)) {
/*  98 */       throw BcBusinessExceptionFactory.create(51200);
/*     */     }
/* 100 */     return codigoPostal;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\ValidateEstimatedDeliveryDateRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */