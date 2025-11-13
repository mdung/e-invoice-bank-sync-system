import { useState } from 'react'
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import {
  Box,
  Button,
  Paper,
  Table,
  TableBody,
  TableCell,
  TableContainer,
  TableHead,
  TableRow,
  Dialog,
  DialogTitle,
  DialogContent,
  DialogActions,
  TextField,
  Chip,
} from '@mui/material'
import { Upload as UploadIcon, Sync as SyncIcon } from '@mui/icons-material'
import { api } from '../../api/axios'

export default function BankTransactions() {
  const [uploadDialog, setUploadDialog] = useState(false)
  const [selectedAccount, setSelectedAccount] = useState('')
  const [file, setFile] = useState(null)
  const queryClient = useQueryClient()

  const { data: accounts = [] } = useQuery({
    queryKey: ['bank-accounts'],
    queryFn: async () => {
      const response = await api.get('/bank-accounts')
      return response.data.data
    },
  })

  const { data: transactions = [] } = useQuery({
    queryKey: ['bank-transactions'],
    queryFn: async () => {
      const response = await api.get('/bank-transactions')
      return response.data.data
    },
  })

  const uploadMutation = useMutation({
    mutationFn: (formData) => api.post('/bank-transactions/upload', formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    }),
    onSuccess: () => {
      queryClient.invalidateQueries(['bank-transactions'])
      setUploadDialog(false)
    },
  })

  const syncMutation = useMutation({
    mutationFn: (accountId) => api.post('/bank-transactions/sync', null, {
      params: { bankAccountId: accountId },
    }),
    onSuccess: () => {
      queryClient.invalidateQueries(['bank-transactions'])
    },
  })

  const handleUpload = () => {
    const formData = new FormData()
    formData.append('file', file)
    formData.append('bankAccountId', selectedAccount)
    uploadMutation.mutate(formData)
  }

  const getStatusColor = (status) => {
    const colors = {
      NEW: 'default',
      MATCHED: 'success',
      IGNORED: 'warning',
      SUSPICIOUS: 'error',
    }
    return colors[status] || 'default'
  }

  return (
    <div>
      <Box display="flex" justifyContent="space-between" alignItems="center" mb={2}>
        <h2>Bank Transactions</h2>
        <Box>
          <Button
            variant="outlined"
            startIcon={<SyncIcon />}
            onClick={() => {
              if (selectedAccount) {
                syncMutation.mutate(selectedAccount)
              }
            }}
            sx={{ mr: 2 }}
          >
            Sync from API
          </Button>
          <Button
            variant="contained"
            startIcon={<UploadIcon />}
            onClick={() => setUploadDialog(true)}
          >
            Upload File
          </Button>
        </Box>
      </Box>

      <TableContainer component={Paper}>
        <Table>
          <TableHead>
            <TableRow>
              <TableCell>Date</TableCell>
              <TableCell>Description</TableCell>
              <TableCell>Reference</TableCell>
              <TableCell>Amount</TableCell>
              <TableCell>Status</TableCell>
              <TableCell>Matched Invoice</TableCell>
            </TableRow>
          </TableHead>
          <TableBody>
            {transactions.map((transaction) => (
              <TableRow key={transaction.id}>
                <TableCell>{transaction.transactionDate}</TableCell>
                <TableCell>{transaction.description}</TableCell>
                <TableCell>{transaction.reference}</TableCell>
                <TableCell>${transaction.amount}</TableCell>
                <TableCell>
                  <Chip label={transaction.status} color={getStatusColor(transaction.status)} size="small" />
                </TableCell>
                <TableCell>
                  {transaction.matchedInvoiceId ? `Invoice #${transaction.matchedInvoiceId}` : '-'}
                </TableCell>
              </TableRow>
            ))}
          </TableBody>
        </Table>
      </TableContainer>

      <Dialog open={uploadDialog} onClose={() => setUploadDialog(false)}>
        <DialogTitle>Upload Transactions</DialogTitle>
        <DialogContent>
          <TextField
            fullWidth
            margin="normal"
            select
            label="Bank Account"
            value={selectedAccount}
            onChange={(e) => setSelectedAccount(e.target.value)}
            SelectProps={{ native: true }}
          >
            <option value="">Select Account</option>
            {accounts.map((account) => (
              <option key={account.id} value={account.id}>
                {account.bankName} - {account.accountNumber}
              </option>
            ))}
          </TextField>
          <input
            type="file"
            accept=".csv,.xlsx"
            onChange={(e) => setFile(e.target.files[0])}
            style={{ marginTop: 16 }}
          />
        </DialogContent>
        <DialogActions>
          <Button onClick={() => setUploadDialog(false)}>Cancel</Button>
          <Button variant="contained" onClick={handleUpload} disabled={!file || !selectedAccount}>
            Upload
          </Button>
        </DialogActions>
      </Dialog>
    </div>
  )
}

