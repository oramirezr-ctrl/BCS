/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.core.exceptions.BcException;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.TerminalOptions;
/*     */ import com.synthesis.bridge.bcore.operations.base.Rule;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.IOperatorSessionLiverpoolDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.daos.ITerminalStateLiverpoolDAO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.TerminalStateLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.retailModel.TerminalLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateAndUpdateTerminalStatusGSARule
/*     */   extends BusinessAbstractRule
/*     */   implements Rule
/*     */ {
/*  28 */   private static final Logger logger = Logger.getLogger(ValidateAndUpdateTerminalStatusGSARule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  31 */     (new ContextAssertions(context)).mandatory("storeOptions", StoreLiverpoolOptions.class)
/*  32 */       .mandatory("storeCode", String.class).mandatory("terminalCode", String.class);
/*     */     
/*  34 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  35 */     String terminalCode = (String)context.get("terminalCode");
/*     */     
/*  37 */     ITerminalStateLiverpoolDAO terminalStatusDao = (ITerminalStateLiverpoolDAO)DaoFactory.create(ITerminalStateLiverpoolDAO.class);
/*     */     
/*  39 */     ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  40 */     boolean isKiosco = Util.isKioskoTerminal(context, terminalDao);
/*  41 */     boolean allowsTransaction = false;
/*  42 */     boolean isSignOn = context.getBool("isSignOn", false);
/*     */     try {
/*  44 */       long inicio = System.currentTimeMillis();
/*  45 */       logger.error("isSignOn" + isSignOn);
/*  46 */       allowsTransaction = terminalStatusDao.validateAndUpdateTerminal(context, terminalCode, storeOptions, isKiosco);
/*  47 */       long fin = System.currentTimeMillis();
/*  48 */       double tiempo = ((fin - inicio) / 1000L);
/*  49 */       logger.error("tiempo" + tiempo);
/*  50 */     } catch (Exception e) {
/*  51 */       logger.error("terminalStatusDao validateAndUpdateTerminal - Error: " + e);
/*  52 */       if (isSignOn) {
/*  53 */         throw BcBusinessExceptionFactory.create(11181);
/*     */       }
/*     */     } 
/*  56 */     if (!allowsTransaction && isSignOn) {
/*  57 */       throw BcBusinessExceptionFactory.create(11179);
/*     */     }
/*     */     
/*  60 */     if (isSignOn) {
/*     */       try {
/*  62 */         long inicio = System.currentTimeMillis();
/*  63 */         logger.error("validateStoreOpen");
/*  64 */         terminalStatusDao.validateStoreOpen();
/*  65 */         long fin = System.currentTimeMillis();
/*  66 */         double tiempo = ((fin - inicio) / 1000L);
/*  67 */         logger.error("tiempo" + tiempo);
/*  68 */       } catch (BcException bce) {
/*  69 */         logger.error("Error validateStoreOpen" + bce);
/*  70 */         if (bce.getCode() == 11) {
/*     */           
/*  72 */           if (context.get("terminalState") instanceof TerminalStateLiverpool) {
/*  73 */             TerminalStateLiverpool terminalStateLiverpool = (TerminalStateLiverpool)context.get("terminalState");
/*  74 */             terminalStateLiverpool.setStatus(0);
/*     */           } 
/*     */           
/*  77 */           throw BcBusinessExceptionFactory.create(10052);
/*     */         } 
/*  79 */         throw bce;
/*     */       } 
/*     */     }
/*     */ 
/*     */ 
/*     */ 
/*     */     
/*  86 */     IOperatorSessionLiverpoolDAO oslDao = (IOperatorSessionLiverpoolDAO)DaoFactory.create(IOperatorSessionLiverpoolDAO.class);
/*  87 */     String operatorName = (String)context.get("userName");
/*     */     
/*  89 */     Integer terminalType = null;
/*     */ 
/*     */ 
/*     */     
/*  93 */     TerminalLiverpool terminal = (TerminalLiverpool)context.get("terminal");
/*     */     
/*  95 */     if (terminalCode != null) {
/*  96 */       if (terminal == null) {
/*  97 */         logger.error("terminal is null");
/*  98 */         long inicio = System.currentTimeMillis();
/*  99 */         terminal = (TerminalLiverpool)terminalDao.findByTerminalCode(terminalCode);
/* 100 */         long fin = System.currentTimeMillis();
/* 101 */         double tiempo = ((fin - inicio) / 1000L);
/* 102 */         logger.error("tiempo" + tiempo);
/*     */       } 
/*     */       
/* 105 */       if (terminal != null && terminal.getNvram() != null) {
/* 106 */         logger.error("terminal in nvram");
/* 107 */         long inicio = System.currentTimeMillis();
/* 108 */         terminalType = terminal.getNvram().getTerminalType();
/* 109 */         long fin = System.currentTimeMillis();
/* 110 */         double tiempo = ((fin - inicio) / 1000L);
/* 111 */         logger.error("tiempo" + tiempo);
/*     */       } 
/* 113 */       logger.error("terminal" + terminalType);
/*     */     } 
/*     */ 
/*     */     
/* 117 */     boolean operatorConnectedOnMultipleTerminalsParameter = false;
/*     */     
/* 119 */     TerminalOptions terminalOptions = (TerminalOptions)context.get("terminalOptions");
/*     */     
/* 121 */     if (terminalOptions != null && terminalOptions.getOperatorConnectedOnMultipleTerminalsParameter() != null)
/*     */     {
/* 123 */       operatorConnectedOnMultipleTerminalsParameter = terminalOptions.getOperatorConnectedOnMultipleTerminalsParameter().booleanValue();
/*     */     }
/*     */     
/* 126 */     if (operatorConnectedOnMultipleTerminalsParameter) {
/* 127 */       return null;
/*     */     }
/*     */     
/* 130 */     if (isSignOn) {
/* 131 */       logger.error("isSignOn" + isSignOn + " operatorConnectedOnMultipleTerminalsParameter:" + operatorConnectedOnMultipleTerminalsParameter);
/* 132 */       long inicio = System.currentTimeMillis();
/* 133 */       oslDao.createOperatorSessionLiverpool(context, operatorName, terminalCode, terminalType);
/* 134 */       long fin = System.currentTimeMillis();
/* 135 */       double tiempo = ((fin - inicio) / 1000L);
/* 136 */       logger.error("tiempo" + tiempo);
/*     */     } else {
/* 138 */       logger.error("!isSingOn");
/* 139 */       long inicio = System.currentTimeMillis();
/* 140 */       oslDao.deleteOperatorSessionLiverpool(context, operatorName, terminalType);
/* 141 */       long fin = System.currentTimeMillis();
/* 142 */       double tiempo = ((fin - inicio) / 1000L);
/* 143 */       logger.error("tiempo" + tiempo);
/*     */     } 
/*     */     
/* 146 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\ValidateAndUpdateTerminalStatusGSARule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */