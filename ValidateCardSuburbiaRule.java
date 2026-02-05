/*     */ package com.synthesis.bridge.liverpool.bcore.business.rules.payments.card;
/*     */ 
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcAdditionalDataRequiredException;
/*     */ import com.synthesis.bridge.bcore.business.exceptions.BcBusinessExceptionFactory;
/*     */ import com.synthesis.bridge.bcore.business.representations.EntryMethodData;
/*     */ import com.synthesis.bridge.bcore.business.rules.BusinessAbstractRule;
/*     */ import com.synthesis.bridge.bcore.business.rules.ContextAssertions;
/*     */ import com.synthesis.bridge.bcore.core.Context;
/*     */ import com.synthesis.bridge.bcore.daos.DaoFactory;
/*     */ import com.synthesis.bridge.bcore.daos.ITerminalDAO;
/*     */ import com.synthesis.bridge.bcore.entities.StoreOptions;
/*     */ import com.synthesis.bridge.bcore.entities.requests.FieldRequest;
/*     */ import com.synthesis.bridge.bcore.entities.session.OperatorSession;
/*     */ import com.synthesis.bridge.bcore.entities.transactions.TransactionSubtype;
/*     */ import com.synthesis.bridge.bcore.operations.exceptions.BcBusinessException;
/*     */ import com.synthesis.bridge.liverpool.bcore.ConstantsLiverpoolModel;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddCardPaymentLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddEWalletPaymentOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.operations.payments.AddRedemptionMonederoLiverpoolOperation;
/*     */ import com.synthesis.bridge.liverpool.bcore.business.util.ValidatorUtilsLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.StoreLiverpoolOptions;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.BankLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.InputMessageLiverpoolDTO;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.business.LiverpoolCardPrefix;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.requests.FieldLiverpoolRequest;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TicketLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.entities.transactions.TransactionSubtypeLiverpool;
/*     */ import com.synthesis.bridge.liverpool.bcore.util.Util;
/*     */ import java.util.ArrayList;
/*     */ import java.util.List;
/*     */ import org.apache.commons.lang.StringUtils;
/*     */ import org.apache.log4j.Logger;
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ public class ValidateCardSuburbiaRule
/*     */   extends BusinessAbstractRule
/*     */ {
/*  45 */   private Logger logger = Logger.getLogger(getClass());
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   protected String doIt(Context context) {
/*  55 */     (new ContextAssertions(context)).optional("storeOptions", StoreOptions.class)
/*  56 */       .optional("cardPrefix", LiverpoolCardPrefix.class)
/*  57 */       .optional("cardPaymentResponseDto", InputMessageLiverpoolDTO.class);
/*     */     
/*  59 */     StoreLiverpoolOptions storeOptions = (StoreLiverpoolOptions)context.get("storeOptions");
/*     */     
/*  61 */     InputMessageLiverpoolDTO inputDto = (InputMessageLiverpoolDTO)context.get("cardPaymentResponseDto");
/*     */     
/*  63 */     boolean isConsulting = context.getBool("consulting", false);
/*     */     
/*  65 */     if (storeOptions != null && inputDto != null) {
/*     */       
/*  67 */       if (Util.isMonederoRobustecido(storeOptions, inputDto)) {
/*  68 */         if (context.getString("thisOperation") != null) {
/*  69 */           if (!context.getString("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()))
/*  70 */             return null; 
/*     */         } else {
/*  72 */           return null;
/*     */         } 
/*     */       }
/*     */ 
/*     */       
/*  77 */       String account = "";
/*     */       
/*  79 */       if (inputDto.getAccount() != null) {
/*  80 */         account = inputDto.getAccount();
/*     */       }
/*     */       
/*  83 */       String cardType = (String)context.get("cardPaymentCardType");
/*     */ 
/*     */ 
/*     */ 
/*     */       
/*  88 */       boolean isAddcardoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddCardPaymentLiverpoolOperation.class.getName()));
/*     */ 
/*     */       
/*  91 */       boolean isAddEwalletoperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddEWalletPaymentOperation.class.getName()));
/*     */       
/*  93 */       this.logger.debug("cardType: " + cardType + " isAddcardoperation: " + isAddcardoperation);
/*     */       
/*  95 */       ITerminalDAO terminalDao = (ITerminalDAO)DaoFactory.create(ITerminalDAO.class);
/*  96 */       boolean isKioscoTcp = false;
/*  97 */       boolean isKioscoSbb = Util.isKioskoTerminal(context, terminalDao);
/*  98 */       boolean ignoreEmployeeValidation = (isKioscoSbb && (isAddcardoperation || isAddEwalletoperation));
/*     */       
/* 100 */       if (Util.isSuburbiaTerminal(context, terminalDao) && (isKioscoSbb || Util.isTCPIPTerminal(context, terminalDao))) {
/* 101 */         isKioscoTcp = true;
/*     */       }
/*     */       
/* 104 */       if (account.length() == 16) {
/* 105 */         if (storeOptions.getBinesVisaSuburbia() != null) {
/* 106 */           String[] binesVisaSuburbiaArr = storeOptions.getBinesVisaSuburbia().split(";");
/* 107 */           if (binesVisaSuburbiaArr.length > 0) {
/* 108 */             for (int i = 0; i < binesVisaSuburbiaArr.length; i++) {
/* 109 */               String[] binVisaSuburbiaArr = binesVisaSuburbiaArr[i].split("=");
/* 110 */               String prefix = binVisaSuburbiaArr[0];
/* 111 */               if (account.startsWith(prefix)) {
/* 112 */                 if (isAddEwalletoperation) {
/* 113 */                   String ewallet = binVisaSuburbiaArr[7];
/* 114 */                   if (StringUtils.isEmpty(ewallet) || !ewallet.equals("true")) {
/* 115 */                     throw BcBusinessExceptionFactory.create(11099);
/*     */                   }
/*     */                 } 
/* 118 */                 if (isAddcardoperation && !storeOptions.isVisaSuburbia()) {
/* 119 */                   return null;
/*     */                 }
/*     */                 
/* 122 */                 cardType = "bancariaPropiaSuburbia";
/* 123 */                 if (isConsulting)
/*     */                 {
/*     */                   
/* 126 */                   if (!Util.isNotApplyCvv(isConsulting, cardType, account, storeOptions, context)) {
/* 127 */                     validateSecurityCode(inputDto.getCvv2(), context);
/*     */                   }
/*     */                 }
/*     */ 
/*     */                 
/* 132 */                 context.put("tenderLiverpool", ConstantsLiverpoolModel.TenderConstants.BANCARIA_PROPIA_SUBURBIA_TENDER);
/*     */                 
/* 134 */                 inputDto.setLogo(binVisaSuburbiaArr[1]);
/* 135 */                 inputDto.setHasWallet(new Boolean(binVisaSuburbiaArr[4]));
/* 136 */                 inputDto.setHasFirstDayDiscount(Boolean.FALSE);
/*     */                 
/* 138 */                 LiverpoolCardPrefix cardPrefix = new LiverpoolCardPrefix();
/* 139 */                 cardPrefix.setCardLength(16);
/* 140 */                 cardPrefix.setEnabled(Boolean.TRUE);
/* 141 */                 cardPrefix.setType(1);
/* 142 */                 cardPrefix.setConfigTenderStoreId(ConstantsLiverpoolModel.TenderConstants.BANCARIA_PROPIA_SUBURBIA_TENDER);
/* 143 */                 cardPrefix.setPrefix(prefix);
/* 144 */                 cardPrefix.setPrefixLength(prefix.length());
/* 145 */                 BankLiverpool bankLiverpool = null;
/* 146 */                 if (isKioscoTcp && context.get("cardPrefix") != null) {
/* 147 */                   bankLiverpool = ((LiverpoolCardPrefix)context.get("cardPrefix")).getBankLiverpool();
/*     */                 }
/* 149 */                 if (StringUtils.isNotBlank(binVisaSuburbiaArr[3]) && StringUtils.isNumeric(binVisaSuburbiaArr[3]) && bankLiverpool == null) {
/* 150 */                   bankLiverpool = new BankLiverpool();
/* 151 */                   bankLiverpool.setId(Integer.parseInt(binVisaSuburbiaArr[3]));
/*     */                 } 
/* 153 */                 cardPrefix.setBankLiverpool(bankLiverpool);
/*     */                 
/* 155 */                 context.put("cardPrefix", cardPrefix);
/* 156 */                 boolean isEmployee = true;
/*     */                 try {
/* 158 */                   if (binVisaSuburbiaArr[2] != null && (new Boolean(binVisaSuburbiaArr[2])).booleanValue()) {
/* 159 */                     isEmployee = false;
/*     */                   }
/* 161 */                 } catch (Exception e) {
/* 162 */                   this.logger.error("Error:" + e, e);
/*     */                 } 
/* 164 */                 if (isEmployee) {
/* 165 */                   inputDto.setIsEmployeeDilisa(Boolean.TRUE);
/* 166 */                 } else if (!ValidatorUtilsLiverpool.validateEmployeeSuburbia(context) && !ignoreEmployeeValidation) {
/* 167 */                   throw BcBusinessExceptionFactory.create(11096);
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           }
/*     */         } 
/*     */         
/* 174 */         if ((cardType == null || !cardType.equals("bancariaPropiaSuburbia")) && 
/* 175 */           storeOptions.getBinesSuburbia() != null) {
/* 176 */           String[] binesSuburbiaArr = storeOptions.getBinesSuburbia().split(";");
/* 177 */           if (binesSuburbiaArr.length > 0) {
/* 178 */             for (int i = 0; i < binesSuburbiaArr.length; i++) {
/* 179 */               String[] binSuburbiaArr = binesSuburbiaArr[i].split("=");
/* 180 */               String prefix = binSuburbiaArr[0];
/* 181 */               String name = "";
/* 182 */               if (inputDto.getNombre() != null) {
/* 183 */                 name = inputDto.getNombre();
/*     */               }
/*     */               
/* 186 */               if (account.startsWith(prefix) && StringUtils.isEmpty(name.trim())) {
/* 187 */                 cardType = "dilisaSuburbia";
/* 188 */                 context.put("tenderLiverpool", ConstantsLiverpoolModel.TenderConstants.DILISA_SUBURBIA_TENDER);
/*     */                 
/* 190 */                 inputDto.setNewDilisa(true);
/* 191 */                 inputDto.setLogo(binSuburbiaArr[1]);
/* 192 */                 inputDto.setHasWallet(new Boolean(binSuburbiaArr[4]));
/* 193 */                 inputDto.setHasFirstDayDiscount(new Boolean(binSuburbiaArr[5]));
/* 194 */                 boolean isEmployee = true;
/*     */                 try {
/* 196 */                   if (binSuburbiaArr[2] != null && (new Boolean(binSuburbiaArr[2])).booleanValue()) {
/* 197 */                     isEmployee = false;
/*     */                   }
/* 199 */                 } catch (Exception e) {
/* 200 */                   this.logger.error("Error:" + e, e);
/*     */                 } 
/*     */                 
/* 203 */                 if (isEmployee) {
/* 204 */                   inputDto.setIsEmployeeDilisa(Boolean.TRUE);
/* 205 */                 } else if (!ValidatorUtilsLiverpool.validateEmployeeSuburbia(context) && !ignoreEmployeeValidation) {
/* 206 */                   throw BcBusinessExceptionFactory.create(11096);
/*     */                 } 
/*     */                 
/* 209 */                 TicketLiverpool ticket = (TicketLiverpool)context.get("transaction");
/*     */                 
/* 211 */                 boolean isValidateAccountEmployee = context.getBool("isValidateAccountEmployee", false);
/*     */                 
/* 213 */                 boolean isAbono = context.getBool("isAbonoPromo", false);
/*     */                 
/* 215 */                 boolean isTraspaso = false;
/* 216 */                 if (ticket != null && ticket.getAdditionalSubType() != null && (ticket.getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO) || ticket
/* 217 */                   .getAdditionalSubType().is(TransactionSubtypeLiverpool.SALE_MONEDERO_PROMASS)) && ticket
/* 218 */                   .getMonederoElectronicoEmision() != null && !ticket.getMonederoElectronicoEmision().trim().equals("")) {
/* 219 */                   isTraspaso = true;
/*     */                 }
/*     */                 
/* 222 */                 TransactionSubtype transactionType = null;
/*     */                 
/* 224 */                 if (ticket != null) {
/* 225 */                   transactionType = ticket.getType();
/* 226 */                 } else if (isConsulting) {
/* 227 */                   transactionType = TransactionSubtypeLiverpool.CONSULTATION;
/* 228 */                   context.put("account", account);
/*     */                 } 
/*     */                 
/* 231 */                 if (transactionType != null && 
/*     */                   
/* 233 */                   !transactionType.is(TransactionSubtypeLiverpool.CANCEL_TRANSACTION) && !isValidateAccountEmployee) {
/*     */ 
/*     */                   
/* 236 */                   EntryMethodData inputType = (EntryMethodData)context.get("entryMethod");
/* 237 */                   boolean isKiosco = Util.isKioskoTerminal(context, terminalDao);
/* 238 */                   if (!storeOptions.isTecleaTarjeta() && inputType != null && inputType.is(EntryMethodData.KYD) && 
/* 239 */                     !cardType.equals("dilisaSuburbia") && 
/* 240 */                     !cardType.equals("bancariaPropiaSuburbia") && !isKiosco)
/*     */                   {
/* 242 */                     throw BcBusinessExceptionFactory.create(11138);
/*     */                   }
/*     */ 
/*     */                   
/* 246 */                   boolean isAddRedemptionMonederoOperation = (context.get("thisOperation") != null && context.get("thisOperation").equals(AddRedemptionMonederoLiverpoolOperation.class.getName()));
/*     */                   
/* 248 */                   context.put("cardPaymentCardType", cardType);
/*     */                   
/* 250 */                   if (!isKioscoTcp && isAddRedemptionMonederoOperation && Util.isSuburbiaCardWithoutWallet(context)) {
/* 251 */                     throw BcBusinessExceptionFactory.create(51058);
/*     */                   }
/*     */                   
/* 254 */                   if ((!isAbono && 
/* 255 */                     !transactionType.is(TransactionSubtype.RETURN) && 
/* 256 */                     !cardType.equals("monedero")) || (isTraspaso && cardType
/*     */                     
/* 258 */                     .equals("monedero")))
/*     */                   {
/*     */                     
/* 261 */                     if (!Util.isNotApplyCvv(isConsulting, cardType, account, storeOptions, context)) {
/* 262 */                       validateSecurityCode(inputDto.getCvv2(), context);
/*     */                     }
/*     */                   }
/*     */                   
/* 266 */                   LiverpoolCardPrefix cardPrefix = new LiverpoolCardPrefix();
/* 267 */                   cardPrefix.setCardLength(16);
/* 268 */                   cardPrefix.setEnabled(Boolean.TRUE);
/* 269 */                   cardPrefix.setType(1);
/* 270 */                   cardPrefix.setConfigTenderStoreId(ConstantsLiverpoolModel.TenderConstants.DILISA_SUBURBIA_TENDER);
/* 271 */                   cardPrefix.setPrefix(prefix);
/* 272 */                   cardPrefix.setPrefixLength(prefix.length());
/* 273 */                   BankLiverpool bankLiverpool = null;
/* 274 */                   if (isKioscoTcp && context.get("cardPrefix") != null) {
/* 275 */                     bankLiverpool = ((LiverpoolCardPrefix)context.get("cardPrefix")).getBankLiverpool();
/*     */                   }
/* 277 */                   if (StringUtils.isNotBlank(binSuburbiaArr[3]) && StringUtils.isNumeric(binSuburbiaArr[3]) && bankLiverpool == null) {
/* 278 */                     bankLiverpool = new BankLiverpool();
/* 279 */                     bankLiverpool.setId(Integer.parseInt(binSuburbiaArr[3]));
/*     */                   } 
/* 281 */                   cardPrefix.setBankLiverpool(bankLiverpool);
/* 282 */                   context.put("cardPrefix", cardPrefix);
/*     */                 } 
/*     */               } 
/*     */             } 
/*     */           }
/*     */         } 
/*     */       } 
/*     */       
/* 290 */       context.put("cardPaymentCardType", cardType);
/*     */     } 
/* 292 */     return null;
/*     */   }
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */ 
/*     */   
/*     */   private void validateSecurityCode(String cvv2, Context context) {
/* 303 */     if (context.getBool("trustedClient", false)) {
/*     */       return;
/*     */     }
/*     */     
/* 307 */     EntryMethodData entryMethod = (EntryMethodData)context.get("entryMethod");
/* 308 */     if (entryMethod != null && entryMethod.equals(EntryMethodData.KYD)) {
/*     */       return;
/*     */     }
/* 311 */     OperatorSession session = (OperatorSession)context.get("session");
/*     */     
/* 313 */     if (cvv2 == null) {
/*     */       
/*     */       try {
/* 316 */         (new ContextAssertions(context)).mandatory("cardPaymentinputCvv", String.class);
/* 317 */       } catch (BcBusinessException e) {
/* 318 */         FieldLiverpoolRequest fieldRequest = new FieldLiverpoolRequest("cardPaymentinputCvv", "alphanumeric", "", "labelInputCvvTitle");
/*     */ 
/*     */         
/* 321 */         if (session != null) {
/* 322 */           session.addFieldRequest((FieldRequest)fieldRequest);
/* 323 */           throw new BcAdditionalDataRequiredException(session.getFieldRequests());
/*     */         } 
/* 325 */         List fieldRequests = new ArrayList();
/* 326 */         fieldRequests.add(fieldRequest);
/* 327 */         throw new BcAdditionalDataRequiredException(fieldRequests);
/*     */       } 
/*     */     }
/*     */ 
/*     */     
/* 332 */     if (!StringUtils.isNumeric(cvv2)) {
/* 333 */       throw BcBusinessExceptionFactory.create(11094);
/*     */     }
/*     */     
/* 336 */     if (cvv2 != null && cvv2.length() != 3 && cvv2.length() != 0)
/* 337 */       throw BcBusinessExceptionFactory.create(11094); 
/*     */   }
/*     */ }


/* Location:              C:\Users\ORAMIREZR\Downloads\bridge-server-rest-liverpool\WEB-INF\lib\bridge-business-components-liverpool-3.70.10.07.jar!\com\synthesis\bridge\liverpool\bcore\business\rules\payments\card\ValidateCardSuburbiaRule.class
 * Java compiler version: 4 (48.0)
 * JD-Core Version:       1.1.3
 */