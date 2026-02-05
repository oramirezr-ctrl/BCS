/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddRedemptionMonederoLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.printer.vcl.FormatUtilsLiverpool;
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
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardTypeRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  32 */   public static final Logger logger = Logger.getLogger(ValidateCardTypeRule.class);
/*     */   
/*     */   protected String doIt(Context context) {
/*  35 */     (new ContextAssertions(context))
/*  36 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class)
/*  37 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  38 */       .mandatory("storeOptions", StoreOptions.class)
/*  39 */       .optional("transaction", TicketLiverpool.class);
/*     */     
/*  41 */     logger.debug("ValidateCardTypeRule.CARD_PAYMENT_RESPONSE_DTO: " + context.get("cardPaymentResponseDto"));
/*  42 */     logger.debug("ValidateCardTypeRule.CARD_PREFIX: " + context.get("cardPrefix"));
/*  43 */     logger.debug("ValidateCardTypeRule.STORE_OPTIONS: " + context.get("storeOptions"));
/*  44 */     logger.debug("ValidateCardTypeRule.TRANSACTION: " + context.get("transaction"));
/*     */ 
/*     */     
/*  47 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*  48 */     LiverpoolCardPrefix prefix = (LiverpoolCardPrefix)context.get("cardPrefix");
/*  49 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*  50 */     String lpcBankCode = storeOptions.getLpcBankCode();
/*     */     
/*  52 */     if (Util.isMonederoRobustecido(storeOptions, inputDto) || Util.isMonederoWeb(context)) {
/*  53 */       return null;
/*     */     }
/*     */     
/*  56 */     String cardType = (String)context.get("cardPaymentCardType");
/*     */     
/*  58 */     logger.debug("cardType: " + cardType);
/*     */     
/*  60 */     if (cardType != null && (cardType
/*  61 */       .equals("bancariaPropiaSuburbia") || cardType
/*  62 */       .equals("dilisaSuburbia") || cardType
/*  63 */       .equals("VALE_SUBURBIA"))) {
/*  64 */       return null;
/*     */     }
/*     */     
/*  67 */     String account = null;
/*     */     
/*  69 */     String logo = null;
/*     */     
/*  71 */     if (inputDto != null) {
/*  72 */       account = inputDto.getAccount();
/*     */     }
/*  74 */     logger.debug("NAPSEMEX-4036 Account: " + FormatUtilsLiverpool.maskAccount(account));
/*  75 */     if (account != null) {
/*     */       
/*  77 */       if (!StringUtils.isNumeric(account) || StringUtils.isEmpty(account)) {
/*  78 */         if (context.getBool("consulting", false)) {
/*  79 */           throw BcBusinessExceptionFactory.create(51051);
/*     */         }
/*  81 */         return null;
/*     */       } 
/*     */       
/*  84 */       logger.debug("prefix: " + prefix);
/*  85 */       TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */       
/*  87 */       if (prefix != null) {
/*     */         
/*  89 */         boolean isMaskAccount = Util.isMaskExternalAccount(account, 8, 4, "0");
/*     */ 
/*     */         
/*  92 */         boolean isCancelTransaction = (ticket != null && ticket.getType() != null && ticket.getType().is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION));
/*     */         
/*  94 */         boolean isEWallet = (context.getBool("isEWallet", false) && storeOptions.isElectronicWallet());
/*     */         
/*  96 */         logger.debug("isCancelTransaction: " + (!isCancelTransaction ? 1 : 0));
/*  97 */         logger.debug("isMaskAccount: " + (!isMaskAccount ? 1 : 0));
/*  98 */         logger.debug("validarCuentaBancaria: " + (!Util.validarCuentaBancaria(account) ? 1 : 0));
/*  99 */         logger.debug("isEWallet: " + (!isEWallet ? 1 : 0));
/* 100 */         logger.debug("NAPSEMEX-4036 account: " + ((account.length() > 6) ? 1 : 0));
/* 101 */         ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*     */         
/* 103 */         if ((Util.isKioskoTerminal(context, terminalDao) || Util.isTCPIPTerminal(context, terminalDao)) && 
/* 104 */           Util.isSuburbiaTerminal(context, terminalDao) && prefix != null && prefix
/*     */           
/* 106 */           .getBankLiverpool() != null && prefix
/* 107 */           .getBankLiverpool().getId() == 99) {
/* 108 */           cardType = "dilisa";
/* 109 */           inputDto.setLogo(Util.asignarLogoVision(account, false));
/*     */         } 
/*     */ 
/*     */ 
/*     */         
/* 114 */         if (!isCancelTransaction && !isMaskAccount && !Util.validarCuentaBancaria(account) && !isEWallet && account.length() > 6 && (
/* 115 */           cardType == null || !cardType.equals("dilisa"))) {
/* 116 */           throw BcBusinessExceptionFactory.create(11099);
/*     */         }
/*     */ 
/*     */         
/* 120 */         if (prefix != null && prefix.getBankLiverpool() != null && prefix
/* 121 */           .getBankLiverpool().getId() == Integer.parseInt(lpcBankCode)) {
/* 122 */           cardType = "bancariaPropia";
/* 123 */           if (account.length() > 6)
/* 124 */             logo = Util.asignarLogoVision(account, true); 
/* 125 */           context.put("isEmployeeLPC", new Boolean(Util.isEmployeeLPC(account)));
/*     */           
/* 127 */           if (Util.isEmpleadoSuburbia(account, context)) {
/* 128 */             logo = "85";
/* 129 */             context.put("isEmployeeLPC", Boolean.TRUE);
/*     */           }
/*     */         
/* 132 */         } else if (prefix != null && prefix.getBankLiverpool() != null && prefix
/* 133 */           .getBankLiverpool().getId() == 99) {
/* 134 */           cardType = "dilisa";
/* 135 */           if (account.length() > 6)
/* 136 */             logo = Util.asignarLogoVision(account, true); 
/*     */         } else {
/* 138 */           cardType = "bancariaExterna";
/*     */         } 
/*     */       } else {
/*     */         
/* 142 */         EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/* 143 */         if (account.length() == storeOptions.getAccountLengthCard() && EntryMethodData.SCNR
/* 144 */           .is(inputType) && ticket != null && ticket
/* 145 */           .getType().is(TransactionSubtype.SALE))
/* 146 */           throw BcBusinessExceptionFactory.create(11509); 
/* 147 */         if (Util.isCardBinesList(storeOptions.getBinesDilisaNip(), account)) {
/* 148 */           cardType = "dilisa";
/* 149 */         } else if (Util.validarCuentaBancaria(account)) {
/* 150 */           cardType = "extranjera";
/* 151 */         } else if (Util.isValeDelDia(account, context)) {
/* 152 */           cardType = "dilisa";
/*     */         } else {
/*     */           
/* 155 */           logger.debug("La tarjeta no es dilisa ni externa se toma como extranjera, si es que no es de empleado ");
/* 156 */           ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/* 157 */           if (cardType == null && 
/* 158 */             !context.getBoolean("isValidateAccountEmployee", Boolean.FALSE).booleanValue() && 
/* 159 */             Util.isWebTerminal(context, terminalDao)) {
/* 160 */             cardType = "extranjera";
/*     */           } else {
/*     */             
/* 163 */             boolean isAddRedemptionMonederoOperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddRedemptionMonederoLiverpoolOperation.class.getName()));
/*     */             
/* 165 */             if (isAddRedemptionMonederoOperation) {
/* 166 */               logger.debug("Account:" + account);
/* 167 */               if (inputType != null) {
/* 168 */                 logger.debug("inputType.method:" + inputType.method);
/*     */               }
/*     */             } 
/* 171 */             cardType = "dilisa";
/*     */           } 
/* 173 */           context.put("cardTypeSettedDefault", Boolean.TRUE);
/*     */         } 
/*     */       } 
/*     */ 
/*     */       
/* 178 */       inputDto.setLogo(logo);
/* 179 */       context.put("cardPaymentCardType", cardType);
/*     */     } 
/*     */ 
/*     */ 
/*     */     
/* 184 */     if (prefix != null && prefix.getBankLiverpool() != null) {
/*     */       
/* 186 */       inputDto.setBankAfiliation(prefix.getBankLiverpool().getBankAfiliation());
/*     */     }
/* 188 */     else if (cardType != null && inputDto != null && (cardType.equalsIgnoreCase("bancariaExterna") || cardType
/* 189 */       .equalsIgnoreCase("extranjera"))) {
/*     */       
/* 191 */       inputDto.setBankAfiliation(storeOptions.getBancomerBankAffiliation());
/*     */     } 
/*     */ 
/*     */     
/* 195 */     return null;
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\ValidateCardTypeRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */